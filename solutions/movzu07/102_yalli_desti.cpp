#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, k;
    cin >> n >> k;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    sort(a.begin(), a.end());

    int best = INT_MAX;
    for (int i = 0; i + k <= n; i++)
        best = min(best, a[i + k - 1] - a[i]);
    cout << best << "\n";
}
