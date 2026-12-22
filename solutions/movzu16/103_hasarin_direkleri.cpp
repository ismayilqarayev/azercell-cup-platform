#include <bits/stdc++.h>
using namespace std;

int main(){
    long long t, len, d;
    cin >> t >> len >> d;
    long long gaps = (len + d - 1) / d;
    cout << (t == 1 ? gaps + 1 : gaps) << "\n";
}
