#include <bits/stdc++.h>
using namespace std;

int main(){
    string want, seen;
    cin >> want >> seen;

    size_t i = 0;
    bool ok = true;
    for (size_t j = 0; j < seen.size(); j++) {
        if (i < want.size() && want[i] == seen[j]) i++;
        else if (j == 0 || seen[j] != seen[j - 1]) { ok = false; break; }
    }
    if (i < want.size()) ok = false;
    cout << (ok ? "BELE" : "XEYR") << "\n";
}
