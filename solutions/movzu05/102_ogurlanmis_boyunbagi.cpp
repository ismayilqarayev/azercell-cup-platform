#include <bits/stdc++.h>
using namespace std;

int main(){
    string a, b;
    cin >> a >> b;
    string twice = a + a;
    string rev(b.rbegin(), b.rend());

    bool ok = a.size() == b.size() &&
        (twice.find(b) != string::npos || twice.find(rev) != string::npos);
    cout << (ok ? "BELE" : "XEYR") << "\n";
}
