#include <bits/stdc++.h>
using namespace std;

int weighings(long long n){
    if (n == 1) return 0;
    return 1 + weighings((n + 2) / 3);
}

int main(){
    long long n;
    cin >> n;
    cout << weighings(n) << "\n";
}
