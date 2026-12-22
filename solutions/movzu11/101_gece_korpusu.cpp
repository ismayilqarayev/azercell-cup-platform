#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    sort(a.begin(), a.end());

    long long total = 0;
    while (n > 3) {
        long long escort = 2 * a[0] + a[n - 2] + a[n - 1];
        long long together = a[0] + 2 * a[1] + a[n - 1];
        total += min(escort, together);
        n -= 2;
    }
    if (n == 3) total += a[0] + a[1] + a[2];
    else total += a[n - 1];
    cout << total << "\n";
}
