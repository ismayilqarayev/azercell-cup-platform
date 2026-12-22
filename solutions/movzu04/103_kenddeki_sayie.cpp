#include <bits/stdc++.h>
using namespace std;

const long long MOD = 1000000007;

int main(){
    long long n, k;
    cin >> n >> k;
    long long base = (k + 1) % MOD, result = 1;
    while (n > 0) {
        if (n % 2 == 1) result = result * base % MOD;
        base = base * base % MOD;
        n /= 2;
    }
    cout << result << "\n";
}
