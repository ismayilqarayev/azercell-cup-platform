#include <bits/stdc++.h>
using namespace std;

// true = çuxur
bool isValley(int n, long long k){
    long long middle = 1LL << (n - 1);
    if (k == middle) return true;
    if (k < middle) return isValley(n - 1, k);
    return !isValley(n - 1, 2 * middle - k);
}

int main(){
    int n;
    long long k;
    cin >> n >> k;
    cout << (isValley(n, k) ? "CUXUR" : "QABAR") << "\n";
}
