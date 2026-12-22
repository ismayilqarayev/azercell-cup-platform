#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n, len, t;
    cin >> n >> len >> t;
    vector<long long> w(n);
    for (auto &x : w) cin >> x;
    sort(w.begin(), w.end());
    w.push_back(len);

    long long lastDrink = 0, prev = 0;
    int stops = 0;
    for (long long x : w) {
        if (x - prev > t) { cout << -1 << "\n"; return 0; }
        if (x - lastDrink > t) { lastDrink = prev; stops++; }
        prev = x;
    }
    cout << stops << "\n";
}
