#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<long long> a(n);
    for (auto &x : a) cin >> x;
    long long gold = *max_element(a.begin(), a.end());

    bool found = false;
    long long silver = 0;
    for (long long x : a)
        if (x != gold && (!found || x > silver)) {
            silver = x;
            found = true;
        }
    if (found) cout << silver << "\n";
    else cout << "YOXDUR\n";
}
