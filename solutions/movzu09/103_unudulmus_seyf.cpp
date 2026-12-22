#include <bits/stdc++.h>
using namespace std;

int n, k;
long long found = 0;

void build(int left, int last, int rest){
    if (left == 0) {
        if (rest == 0) found++;
        return;
    }
    if (rest < left || rest > left * k) return;
    for (int d = 1; d <= k; d++)
        if (d != last) build(left - 1, d, rest - d);
}

int main(){
    int s;
    cin >> n >> k >> s;
    build(n, 0, s);
    cout << found << "\n";
}
