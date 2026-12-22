#include <bits/stdc++.h>
using namespace std;

int main(){
    long long n;
    cin >> n;
    int guards = 0;
    while ((1LL << guards) < n) guards++;
    cout << guards << "\n";
}
