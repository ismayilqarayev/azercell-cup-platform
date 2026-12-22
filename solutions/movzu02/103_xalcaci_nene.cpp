#include <bits/stdc++.h>
using namespace std;

int main(){
    int n, m;
    cin >> n >> m;
    vector<string> g(n);
    for (string &row : g) cin >> row;

    int changes = 0;
    for (int i = 0; i < (n + 1) / 2; i++) {
        for (int j = 0; j < (m + 1) / 2; j++) {
            set<pair<int,int>> cells = {
                {i, j}, {i, m - 1 - j}, {n - 1 - i, j}, {n - 1 - i, m - 1 - j}
            };
            int red = 0;
            for (auto c : cells)
                if (g[c.first][c.second] == '#') red++;
            changes += min(red, (int)cells.size() - red);
        }
    }
    cout << changes << "\n";
}
