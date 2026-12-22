#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n, k;
    cin >> n >> k;

    long long evenings = n;
    long long stubs = n;
    while (stubs >= k) {
        long long fresh = stubs / k;
        evenings += fresh;
        stubs = stubs % k + fresh;
    }
    cout << evenings << "\n";
}
