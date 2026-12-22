#include <bits/stdc++.h>
using namespace std;

int main(){
    const long long MOD = 1000000007;
    int n, k;
    cin >> n >> k;
    vector<bool> broken(n + 1, false);
    for (int i = 0; i < k; i++) {
        int x;
        cin >> x;
        broken[x] = true;
    }

    vector<long long> ways(n + 1, 0);
    ways[0] = 1;
    for (int i = 1; i <= n; i++) {
        if (broken[i]) continue;
        for (int step = 1; step <= 3 && step <= i; step++)
            ways[i] = (ways[i] + ways[i - step]) % MOD;
    }
    cout << ways[n] << "\n";
}
