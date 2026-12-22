#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n;
    cin >> n;
    long long k = 0;
    while ((k + 1) * (k + 1) <= n) k++;
    cout << k << "\n";
}
