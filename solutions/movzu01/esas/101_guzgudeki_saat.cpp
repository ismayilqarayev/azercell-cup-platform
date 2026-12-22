#include <bits/stdc++.h>
using namespace std;

int main(){
    int h, m;
    cin >> h >> m;

    int seen = (h % 12) * 60 + m;
    int real = (720 - seen) % 720;

    int hour = real / 60;
    if (hour == 0) hour = 12;
    cout << hour << " " << real % 60 << "\n";
}
