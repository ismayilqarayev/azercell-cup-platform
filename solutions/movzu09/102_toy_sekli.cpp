#include <bits/stdc++.h>
using namespace std;

int n, m;
bool enemy[10][10], used[10];
long long ways = 0;

void place(int count, int last){
    if (count == n) { ways++; return; }
    for (int x = 1; x <= n; x++) {
        if (used[x] || enemy[last][x]) continue;
        used[x] = true;
        place(count + 1, x);
        used[x] = false;
    }
}

int main(){
    cin >> n >> m;
    for (int i = 0; i < m; i++) {
        int a, b;
        cin >> a >> b;
        enemy[a][b] = enemy[b][a] = true;
    }
    place(0, 0);
    cout << ways << "\n";
}
