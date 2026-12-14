# Kpndza Enterprise Mods — setup

This commit contains the website frontend and Supabase database schema. It is not deployed or connected to a live backend yet.

## Backend setup
1. Create a project at https://supabase.com/dashboard.
2. Open SQL Editor and run all of `supabase/schema.sql`.
3. In Project Settings → API, copy the Project URL and publishable (or anon) key.
4. Replace `YOUR_SUPABASE_PROJECT_URL` and `YOUR_SUPABASE_PUBLISHABLE_OR_ANON_KEY` in `index.html`. Only use the public key here. Never expose a service_role key.
5. In Authentication → URL Configuration, set the deployed site URL and redirect allowlist.
6. Register your own account on the site. In Authentication → Users, copy its UUID. Run the admin promotion SQL at the bottom of `supabase/schema.sql` using your UUID.

## Downloads
Upload release files to a public Supabase Storage bucket or another trusted file host, then save the resulting direct file URL in the mod's `download_url` or `mod_releases.download_url`. Do not link users to GitHub source pages. Only publish tested builds.

## Deploy
Deploy this folder (`kpndza-enterprise-mods`) as the static site root on Cloudflare Pages, Netlify, or another static host. No build command is needed. A private staging site requires host-level access protection; member login only protects member actions, not the static files themselves.

## Included
- Responsive home page and catalogue with search
- Email/password registration and login via Supabase Auth
- Mod detail pages and direct download links
- One review per member per mod (editable via upsert)
- Suggestions and admin status management
- Admin-only mod publishing
- Database row-level security policies
- Multiple release rows per mod can be added in Supabase Table Editor
