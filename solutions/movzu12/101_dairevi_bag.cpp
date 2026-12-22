#include <bits/stdc++.h>
using namespace std;

long long bestLine(const vector<long long> &a, int from, int to){
    long long skip = 0, take = 0;     // əvvəlkindən əvvəlki və əvvəlki cavab
    for (int i = from; i < to; i++) {
        long long now = max(take, skip + a[i]);
        skip = take;
        take = now;
    }
    return take;
}

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    if (n == 1) cout << a[0] << "\n";
    else cout << max(bestLine(a, 0, n - 1), bestLine(a, 1, n)) << "\n";
}
