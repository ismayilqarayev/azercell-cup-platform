#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, k;
    cin >> n >> k;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    sort(a.begin(), a.end());

    int lo = 1, hi = a[n - 1] - a[0];
    while (lo < hi) {
        int mid = lo + (hi - lo + 1) / 2;
        int placed = 1, last = a[0];
        for (int x : a)
            if (x - last >= mid) { placed++; last = x; }
        if (placed >= k) lo = mid;
        else hi = mid - 1;
    }
    cout << lo << "\n";
}
