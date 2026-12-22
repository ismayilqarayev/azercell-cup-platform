#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, w;
    cin >> n >> w;
    const int SHIFT = 10000;
    vector<bool> can(2 * SHIFT + 1, false);
    can[SHIFT] = true;                 // fərq 0
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        vector<bool> next = can;
        for (int d = 0; d <= 2 * SHIFT; d++) {
            if (!can[d]) continue;
            if (d + x <= 2 * SHIFT) next[d + x] = true;
            if (d - x >= 0) next[d - x] = true;
        }
        can = next;
    }
    cout << (can[SHIFT + w] ? "BELE" : "XEYR") << "\n";
}
