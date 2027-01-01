-- جدول بيانات المعلم للتطبيق الأصلي (صف واحد لكل حساب)
create table if not exists public.teacher_data (
  user_id uuid primary key references auth.users(id) on delete cascade,
  payload jsonb not null default '{}'::jsonb,
  updated_at timestamptz not null default now()
);

alter table public.teacher_data enable row level security;

drop policy if exists "teacher_data_select_own" on public.teacher_data;
create policy "teacher_data_select_own" on public.teacher_data
  for select using (auth.uid() = user_id);

drop policy if exists "teacher_data_insert_own" on public.teacher_data;
create policy "teacher_data_insert_own" on public.teacher_data
  for insert with check (auth.uid() = user_id);

drop policy if exists "teacher_data_update_own" on public.teacher_data;
create policy "teacher_data_update_own" on public.teacher_data
  for update using (auth.uid() = user_id) with check (auth.uid() = user_id);

grant select, insert, update on public.teacher_data to authenticated;
