#include <bits/stdc++.h>
using namespace std;

long long before(int gates, long long apples){
    if (gates == 0) return apples;
    return before(gates - 1, 2 * (apples + 1));
}

int main(){
    int n;
    long long m;
    cin >> n >> m;
    cout << before(n, m) << "\n";
}
