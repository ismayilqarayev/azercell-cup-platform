#include <bits/stdc++.h>
using namespace std;

bool isPal(const string &s, int l, int r){
    while (l < r) {
        if (s[l] != s[r]) return false;
        l++; r--;
    }
    return true;
}

int main(){
    string s;
    cin >> s;
    int l = 0, r = (int)s.size() - 1;
    while (l < r && s[l] == s[r]) { l++; r--; }

    bool ok = l >= r || isPal(s, l + 1, r) || isPal(s, l, r - 1);
    cout << (ok ? "BELE" : "XEYR") << "\n";
}
