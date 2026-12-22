#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> a(n + 1);
    for (int i = 1; i <= n; i++) cin >> a[i];

    vector<bool> visited(n + 1, false);
    int cycles = 0;
    for (int i = 1; i <= n; i++) {
        if (visited[i]) continue;
        cycles++;
        for (int v = i; !visited[v]; v = a[v]) visited[v] = true;
    }
    cout << n - cycles << "\n";
}
