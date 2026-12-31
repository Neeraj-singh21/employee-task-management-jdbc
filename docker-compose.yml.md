<!-- Author: Neeraj Singh -->
# docker-compose.yml

Har beginner ko local MySQL install karne me aawaz aati hai — kabhi port clash hota hai, kabhi password bhool jaate ho. Ye file usi jhanjhat ka shortcut hai.

```bash
docker compose up -d
```

Bas itna chalao, aur container apne aap `task_manager_db` bana kar `sql/schema.sql` aur `sql/seed.sql` chala deta hai (`01-` aur `02-` naam isliye diya hai kyunki MySQL init folder alphabetical order me chalta hai).

**Chhota sa catch:** init scripts *sirf pehli baar* chalti hain jab volume khaali hota hai. Agar schema badal kar dobara fresh start karna ho, to `docker compose down -v` chalana padega (dhyan rahe, `-v` purana data uda deta hai).

Agar aap pehle se local MySQL use karte ho to is file ko skip kar sakte ho.
