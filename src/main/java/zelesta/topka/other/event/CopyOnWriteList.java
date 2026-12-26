package zelesta.topka.other.event;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CopyOnWriteList<T> implements List<T> {
    private final T[] fields;

    public CopyOnWriteList(T[] ts) {
        this.fields = ts;
    }

    public CopyOnWriteList(Collection<T> collection) {
        this((T[])collection.toArray());
    }

    public static <T> CopyOnWriteList<T> copy(T[] ts) {
        return new CopyOnWriteList<>((T[])Arrays.copyOf(ts, ts.length));
    }

    @Override
    public int size() {
        return this.fields.length;
    }

    @Override
    public boolean isEmpty() {
        return this.fields.length == 0;
    }

    @Override
    public boolean contains(Object object) {
        for (Object object2 : this.fields) {
            if (object == object2) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Iterator<T> iterator() {
        return new CopyOnWriteList.Inner_tf<>(this.fields, 0);
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(this.fields, this.fields.length);
    }

    @Override
    public <T1> T1[] toArray(T1[] t1s) {
        return (T1[])this.toArray();
    }

    @Override
    public boolean add(T var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object object) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (Object object : collection) {
            if (!this.contains(object)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int var1, Collection<? extends T> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public T get(int var1) {
        return this.fields[var1];
    }

    @Override
    public T set(int var1, T var2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int var1, T var2) {
        throw new UnsupportedOperationException();
    }

    @Override
    public T remove(int var1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(Object object) {
        for (int i = 0; i < this.fields.length; i++) {
            if (object == this.fields[i]) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public int lastIndexOf(Object object) {
        for (int i = this.fields.length - 1; i >= 0; i--) {
            if (object == this.fields[i]) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public ListIterator<T> listIterator() {
        return new CopyOnWriteList.Inner_tf<>(this.fields, 0);
    }

    @Override
    public ListIterator<T> listIterator(int nextIndex) {
        return new CopyOnWriteList.Inner_tf<>(this.fields, nextIndex);
    }

    @Override
    public List<T> subList(int var1, int var2) {
        throw new UnsupportedOperationException();
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_tf<T> implements ListIterator<T> {
        private final T[] fields2;
        private int nextIndex;

        private Inner_tf(T[] ts, int nextIndex) {
            this.fields2 = ts;
            this.nextIndex = nextIndex;
        }

        @Override
        public boolean hasNext() {
            return this.nextIndex < this.fields2.length;
        }

        @Override
        public boolean hasPrevious() {
            return this.nextIndex > 0;
        }

        @Override
        public T next() {
            if (!this.hasNext()) {
                throw new NoSuchElementException();
            } else {
                return this.fields2[this.nextIndex++];
            }
        }

        @Override
        public T previous() {
            if (!this.hasPrevious()) {
                throw new NoSuchElementException();
            } else {
                return this.fields2[--this.nextIndex];
            }
        }

        @Override
        public int nextIndex() {
            return this.nextIndex;
        }

        @Override
        public int previousIndex() {
            return this.nextIndex - 1;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void set(T var1) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void add(T var1) {
            throw new UnsupportedOperationException();
        }
    }
}
