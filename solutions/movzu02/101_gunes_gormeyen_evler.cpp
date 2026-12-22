#include <bits/stdc++.h>
using namespace std;

int main(){
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;

    vector<bool> sunny(n, false);
    int best = 0;
    for (int i = 0; i < n; i++)
        if (a[i] > best) { best = a[i]; sunny[i] = true; }
    best = 0;
    for (int i = n - 1; i >= 0; i--)
        if (a[i] > best) { best = a[i]; sunny[i] = true; }

    int dark = 0;
    for (int i = 0; i < n; i++)
        if (!sunny[i]) dark++;
    cout << dark << "\n";
}
