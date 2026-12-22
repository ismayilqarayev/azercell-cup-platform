#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, W;
    cin >> n >> W;
    vector<long long> plain(W + 1, 0), dusted(W + 1, 0);
    for (int i = 0; i < n; i++) {
        int w;
        long long price;
        cin >> w >> price;
        int half = w / 2;
        for (int c = W; c >= 0; c--) {
            if (c >= w) dusted[c] = max(dusted[c], dusted[c - w] + price);
            if (c >= half) dusted[c] = max(dusted[c], plain[c - half] + price);
            if (c >= w) plain[c] = max(plain[c], plain[c - w] + price);
        }
    }
    cout << max(plain[W], dusted[W]) << "\n";
}
