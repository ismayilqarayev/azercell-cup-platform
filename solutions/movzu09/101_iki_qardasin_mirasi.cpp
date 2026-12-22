#include <bits/stdc++.h>
using namespace std;

int n;
vector<long long> a;
long long best = LLONG_MAX;

void split(int i, long long diff){
    if (i == n) {
        best = min(best, llabs(diff));
        return;
    }
    split(i + 1, diff + a[i]);
    split(i + 1, diff - a[i]);
}

int main(){
    cin >> n;
    a.resize(n);
    for (auto &x : a) cin >> x;
    split(0, 0);
    cout << best << "\n";
}
