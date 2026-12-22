#include <bits/stdc++.h>
using namespace std;

int main(){
    long long h, a, b;
    cin >> h >> a >> b;

    if (h <= a) {
        cout << 1 << "\n";
    } else {
        long long rest = h - a;
        long long speed = a - b;
        cout << (rest + speed - 1) / speed + 1 << "\n";
    }
}
