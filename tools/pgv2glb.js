// Converts garage vehicles (.pgv) to binary glTF (.glb), which Blender and other 3D programs open.
// Usage: node tools/pgv2glb.js <input.pgv | directory> <output directory>
//
// .pgv layout, little-endian (see CarAsset.java):
//   "PGV1", i32 jsonLength, json, i32 rawLength, i32 deflatedLength, zlib mesh data, texture files back to back
// Mesh data: 7 delta-coded u16 streams (x, y, z, u, v, octahedral normal x, y), 3 byte streams
//   (ambient occlusion, mask, lamp id), then delta-coded i32 indices relative to each draw's base vertex.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const PARTS = ['body', 'wheel_fl', 'wheel_fr', 'wheel_rl', 'wheel_rr', 'hub_fl', 'hub_fr', 'hub_rl', 'hub_rr',
    'steer', 'fork', 'swing', 'crank', 'pedal_l', 'pedal_r', 'trainer'];
const partName = p => PARTS[p] ?? `needle_${p - 16}`;

function readPgv(file) {
    const buf = fs.readFileSync(file);
    if (buf.toString('latin1', 0, 4) !== 'PGV1') throw new Error(`${file}: not a vehicle file`);
    let at = 8 + buf.readInt32LE(4);
    const info = JSON.parse(buf.toString('utf8', 8, at));
    const rawLength = buf.readInt32LE(at);
    const deflated = buf.readInt32LE(at + 4);
    at += 8;
    const raw = zlib.inflateSync(buf.subarray(at, at + deflated));
    if (raw.length !== rawLength) throw new Error(`${file}: short mesh data`);
    at += deflated;

    const n = info.verts;
    let pos = 0;
    const streams = Array.from({ length: 7 }, () => {
        const out = new Uint16Array(n);
        for (let i = 0, v = 0; i < n; i++, pos += 2) out[i] = v = (v + raw.readUInt16LE(pos)) & 0xffff;
        return out;
    });
    const bytes = Array.from({ length: 3 }, () => raw.subarray(pos, (pos += n)));
    const indices = new Uint32Array(info.indices);
    for (let i = 0, v = 0; i < indices.length; i++, pos += 4) indices[i] = v = (v + raw.readInt32LE(pos)) | 0;
    if (pos !== raw.length) throw new Error(`${file}: ${raw.length - pos} unread mesh bytes`);

    const images = info.textures.map(t => buf.subarray(at, (at += t.size)));
    if (at !== buf.length) throw new Error(`${file}: ${buf.length - at} unread bytes`);
    return { info, streams, bytes, indices, images };
}

function decodeNormal(ex, ey) {
    let x = (ex / 65535) * 2 - 1;
    let y = (ey / 65535) * 2 - 1;
    const z = 1 - Math.abs(x) - Math.abs(y);
    if (z < 0) [x, y] = [(1 - Math.abs(y)) * (x >= 0 ? 1 : -1), (1 - Math.abs(x)) * (y >= 0 ? 1 : -1)];
    const len = Math.hypot(x, y, z);
    return [x / len, y / len, z / len];
}

// The game draws both sides of a triangle, so some models (veneno) are stored with reversed winding.
function windsAgainstNormals(index, position, normal) {
    let balance = 0;
    for (let i = 0; i < index.length; i += 3) {
        const [a, b, c] = [index[i] * 3, index[i + 1] * 3, index[i + 2] * 3];
        const u = [0, 1, 2].map(k => position[b + k] - position[a + k]);
        const w = [0, 1, 2].map(k => position[c + k] - position[a + k]);
        balance += Math.sign((u[1] * w[2] - u[2] * w[1]) * normal[a]
            + (u[2] * w[0] - u[0] * w[2]) * normal[a + 1] + (u[0] * w[1] - u[1] * w[0]) * normal[a + 2]);
    }
    return balance < 0;
}

function toGlb({ info, streams, bytes, indices, images }) {
    const chunks = [];
    let size = 0;
    const gltf = {
        asset: { version: '2.0', generator: 'pgv2glb' },
        scene: 0, scenes: [{ name: info.id, nodes: [] }], nodes: [], meshes: [], materials: [],
        textures: [], images: [], samplers: [{ magFilter: 9729, minFilter: 9987, wrapS: 10497, wrapT: 10497 }],
        accessors: [], bufferViews: [], buffers: [], extras: info.meta
    };
    const addView = (data, target) => {
        const b = Buffer.from(data.buffer, data.byteOffset, data.byteLength);
        const pad = (4 - (b.length % 4)) % 4;
        gltf.bufferViews.push({ buffer: 0, byteOffset: size, byteLength: b.length, ...(target && { target }) });
        chunks.push(b, Buffer.alloc(pad));
        size += b.length + pad;
        return gltf.bufferViews.length - 1;
    };
    const addAccessor = (data, type, width, componentType, target, bounds) => {
        const accessor = { bufferView: addView(data, target), componentType, count: data.length / width, type };
        if (bounds) {
            accessor.min = Array(width).fill(Infinity);
            accessor.max = Array(width).fill(-Infinity);
            data.forEach((v, i) => {
                accessor.min[i % width] = Math.min(accessor.min[i % width], v);
                accessor.max[i % width] = Math.max(accessor.max[i % width], v);
            });
        }
        gltf.accessors.push(accessor);
        return gltf.accessors.length - 1;
    };

    images.forEach((data, i) => {
        const mimeType = data[0] === 0x89 ? 'image/png' : 'image/jpeg';
        gltf.images.push({ name: `${info.textures[i].kind}_${i}`, mimeType, bufferView: addView(data) });
        gltf.textures.push({ source: i, sampler: 0 });
    });
    const used = new Set();
    for (const m of info.materials) {
        const [r, g, b, a = 1] = m.base;
        const out = {
            name: m.name, alphaMode: m.alpha, doubleSided: true,
            pbrMetallicRoughness: { baseColorFactor: [r, g, b, a], metallicFactor: m.metal, roughnessFactor: m.rough },
            emissiveFactor: m.emissive.slice(0, 3).map(v => Math.min(1, Math.max(0, v))),
            extras: { cls: m.cls, coat: m.coat, tint: m.tint, emissive_gain: m.emissive_gain }
        };
        if (m.alpha === 'MASK') out.alphaCutoff = m.cutoff;
        if (m.tex_base >= 0) out.pbrMetallicRoughness.baseColorTexture = { index: m.tex_base };
        if (m.tex_mr >= 0) out.pbrMetallicRoughness.metallicRoughnessTexture = { index: m.tex_mr };
        if (m.tex_normal >= 0) out.normalTexture = { index: m.tex_normal, scale: m.normal_scale };
        if (m.tex_emissive >= 0) out.emissiveTexture = { index: m.tex_emissive };
        if (m.coat > 0) {
            out.extensions = { KHR_materials_clearcoat: { clearcoatFactor: Math.min(1, m.coat) } };
            used.add('KHR_materials_clearcoat');
        }
        gltf.materials.push(out);
    }
    if (used.size) gltf.extensionsUsed = [...used];

    const byPart = new Map();
    for (const d of info.draws) {
        const position = new Float32Array(d.verts * 3);
        const uv = new Float32Array(d.verts * 2);
        const normal = new Float32Array(d.verts * 3);
        const extra = [0, 1, 2].map(() => new Float32Array(d.verts));
        for (let i = 0; i < d.verts; i++) {
            const v = d.base + i;
            for (let k = 0; k < 3; k++)
                position[i * 3 + k] = info.lo[k] + (streams[k][v] * (info.hi[k] - info.lo[k])) / 65535;
            for (let k = 0; k < 2; k++) uv[i * 2 + k] = d.uv[k] + (streams[3 + k][v] * d.uv[2 + k]) / 65535;
            normal.set(decodeNormal(streams[5][v], streams[6][v]), i * 3);
            for (let k = 0; k < 3; k++) extra[k][i] = bytes[k][v];
        }
        const index = indices.slice(d.first, d.first + d.count);
        if (index.some(i => i >= d.verts)) throw new Error(`${info.id}: index outside its draw`);
        if (windsAgainstNormals(index, position, normal))
            for (let i = 0; i < index.length; i += 3) [index[i + 1], index[i + 2]] = [index[i + 2], index[i + 1]];
        const primitive = {
            attributes: {
                POSITION: addAccessor(position, 'VEC3', 3, 5126, 34962, true),
                NORMAL: addAccessor(normal, 'VEC3', 3, 5126, 34962),
                TEXCOORD_0: addAccessor(uv, 'VEC2', 2, 5126, 34962),
                _AO: addAccessor(extra[0], 'SCALAR', 1, 5126, 34962),
                _MASK: addAccessor(extra[1], 'SCALAR', 1, 5126, 34962),
                _LAMP: addAccessor(extra[2], 'SCALAR', 1, 5126, 34962)
            },
            indices: addAccessor(index, 'SCALAR', 1, 5125, 34963),
            material: d.mat
        };
        if (!byPart.has(d.part)) byPart.set(d.part, []);
        byPart.get(d.part).push(primitive);
    }
    for (const [part, primitives] of [...byPart].sort((a, b) => a[0] - b[0])) {
        gltf.meshes.push({ name: partName(part), primitives });
        gltf.nodes.push({ name: partName(part), mesh: gltf.meshes.length - 1 });
        gltf.scenes[0].nodes.push(gltf.nodes.length - 1);
    }
    gltf.buffers.push({ byteLength: size });

    let json = Buffer.from(JSON.stringify(gltf));
    json = Buffer.concat([json, Buffer.alloc((4 - (json.length % 4)) % 4, 0x20)]);
    const header = Buffer.alloc(20);
    header.write('glTF', 0, 'latin1');
    header.writeUInt32LE(2, 4);
    header.writeUInt32LE(28 + json.length + size, 8);
    header.writeUInt32LE(json.length, 12);
    header.write('JSON', 16, 'latin1');
    const binHeader = Buffer.alloc(8);
    binHeader.writeUInt32LE(size, 0);
    binHeader.write('BIN\0', 4, 'latin1');
    return Buffer.concat([header, json, binHeader, ...chunks]);
}

const [input, output] = process.argv.slice(2);
if (!input || !output) {
    console.error('Usage: node pgv2glb.js <input.pgv | directory> <output directory>');
    process.exit(1);
}
const files = fs.statSync(input).isDirectory()
    ? fs.readdirSync(input).filter(f => f.endsWith('.pgv')).map(f => path.join(input, f))
    : [input];
fs.mkdirSync(output, { recursive: true });
for (const file of files) {
    const car = readPgv(file);
    const target = path.join(output, path.basename(file, '.pgv') + '.glb');
    fs.writeFileSync(target, toGlb(car));
    console.log(`${target}: ${car.info.verts} vertices, ${car.info.indices / 3} triangles, ${car.images.length} textures`);
}
