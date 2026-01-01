package segmentTree;
import java.util.*;

// Segment tree for sum query:
public class SegmentTree {
    int idx = 0 , low = 0 , high;
    int[] st , lazy , arr;
    boolean isLazy = false; // lazy propagation is required only when range updation is required

    SegmentTree(int[] arr , boolean isLazy) {
        this.isLazy = isLazy;
        init(arr);
    }

    SegmentTree(int[] arr) {
        init(arr);
    }

    private void init(int arr[]) {
        int n = arr.length;
        this.arr = arr;
        this.high = n-1;
        this.st = new int[4*n];
        if(this.isLazy) {
            this.lazy = new int[4*n];
        }
        buildTree(this.idx , this.low , this.high);
    }

    private void buildTree(int idx , int low , int high) {
        if(low == high) {
            st[idx] = arr[low];
            return;
        }

        int mid = low + ((high-low) >> 1);
        buildTree(2*idx+1 , low , mid);
        buildTree(2*idx+2 , mid+1 , high);
        st[idx] = st[2*idx+1] + st[2*idx+2];
    }

    // normal range query without lazy propagation:
    public int query(int l , int r) {
        if(!isLazy) {
            return queryUtil(this.idx , this.low , this.high , l , r);
        }
        System.out.println("Cannot Create segment tree with lazy propagation");
        return -1;
    }

    private int queryUtil(int idx , int low , int high , int l , int r) {
        // CASE-1: no overlap -> [l,r][low,high] || [low,high][l,r]
        if(low > r || l > high) return 0;

        // CASE-2: completer overlap -> [l,low,high,r];
        if(low >= l && high <= r) {
            return st[idx];
        }

        // CASE-3: partial overlap:
        int mid = low + ((high-low) >> 1);
        int left = queryUtil(2*idx+1 , low , mid , l , r);
        int right = queryUtil(2*idx+2 , mid+1 , high , l , r);
        return (left + right);
    } 

    // normal point update query without lazy propagation:
    public void update(int i , int val) {
        if(!isLazy) {
            updateUtil(this.idx , this.low , this.high , i , val);
            return;
        }
        System.out.println("Cannot Create segment tree with lazy propagation");
    }

    private void updateUtil(int idx , int low , int high , int i , int val) {
        if(low == high) {
            st[idx] = val;
            return;
        }

        int mid = low + ((high-low) >> 1);

        if(i <= mid) updateUtil(2*idx+1 , low , mid , i , val); // left tree;
        else updateUtil(2*idx+2 , mid+1 , high , i , val); // right tree;

        st[idx] = st[2*idx+1] + st[2*idx+2];
        return;
    }

    // range query with lazy propagation:
    public int lazyQuery(int l , int r) {
        if(isLazy) {
            return lazyQueryUtil(this.idx , this.low , this.high , l , r);
        }
        System.out.println("Cannot perform lazy query as it is forbidden");
        return -1;
    }

    private int lazyQueryUtil(int idx , int low , int high , int l , int r) {
        lazyPropagate(idx , low , high);

        // CASE-1: No overlap [l,r][low,high] || [low , high][l,r];
        if(low > r || l > high) return 0;
        
        // CASE-2: completer overlap -> [l,low,high,r];
        if(low >= l && high <= r) return st[idx];
        
        // CASE-3: partial overlap:
        int mid = low + ((high-low) >> 1);
        int left = lazyQueryUtil(2*idx+1 , low , mid , l , r);
        int right = lazyQueryUtil(2*idx+2 , mid+1 , high , l , r);
        return (left + right);

    }

    // range update with lazy propagation:
    public void lazyUpdate(int l , int r , int val) {
        if(isLazy) {
            lazyUpdateUtil(this.idx , this.low , this.high , l , r , val);
            return;
        }
        System.out.println("Cannot perform lazy query as it is forbidden");
        return;
    }

    private void lazyUpdateUtil(int idx , int low , int high , int l  , int r , int val) {
        lazyPropagate(idx , low , high); // lazy propagation was happening in all the below three cases so do it separately

        // CASE-1: No overlap [l,r][low,high] || [low , high][l,r];
        if(low > r || l > high) {
            return;
        }

        // CASE-2: complete overlap -> [l,low,high,r];
        if(low >= l && high <= r) {
            st[idx] += (high-low+1) * val;
            if(low != high) {
                lazy[2*idx+1] += val;
                lazy[2*idx+2] += val;
            }
            return;
        }

        // CASE-3: partial overlap:
        int mid = low + ((high-low) >> 1);
        lazyUpdateUtil(2*idx+1 , low , mid , l , r,val);
        lazyUpdateUtil(2*idx+2 , mid+1 , high , l , r,val);
        st[idx] = st[2*idx+1] + st[2*idx+2];

    }

    private void lazyPropagate(int idx , int low , int high) {
        if(lazy[idx] == 0) return;
        int children = high-low+1;
        st[idx] += lazy[idx] * children;
        if(low != high) {
            lazy[2*idx+1] += lazy[idx];
            lazy[2*idx+2] += lazy[idx];
        }
        lazy[idx] = 0;
        return;
    }

    public void printTree() {
        for(int i : st) {
            System.out.print(i+" ");
        }
        System.out.println();
    }
}
