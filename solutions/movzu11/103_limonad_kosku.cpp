#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    int five = 0, ten = 0;
    bool ok = true;
    for (int i = 0; i < n; i++) {
        int x;
        cin >> x;
        if (x == 5) five++;
        else if (x == 10) { five--; ten++; }
        else if (ten > 0) { ten--; five--; }
        else five -= 3;
        if (five < 0) ok = false;
    }
    cout << (ok ? "BELE" : "XEYR") << "\n";
}
