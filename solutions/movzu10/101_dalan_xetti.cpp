#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> want(n);
    for (int &x : want) cin >> x;

    stack<int> siding;
    int next = 0;
    for (int wagon = 1; wagon <= n; wagon++) {
        siding.push(wagon);
        while (!siding.empty() && siding.top() == want[next]) {
            siding.pop();
            next++;
            if (next == n) break;
        }
    }
    cout << (siding.empty() ? "BELE" : "XEYR") << "\n";
}
