#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    long long h;
    cin >> n >> h;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;

    long long lo = 1, hi = *max_element(a.begin(), a.end());
    while (lo < hi) {
        long long mid = (lo + hi) / 2;
        long long hours = 0;
        for (long long x : a) hours += (x + mid - 1) / mid;
        if (hours <= h) hi = mid;
        else lo = mid + 1;
    }
    cout << lo << "\n";
}
