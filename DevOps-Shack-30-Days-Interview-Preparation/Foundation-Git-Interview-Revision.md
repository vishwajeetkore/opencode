# Foundation: Git Interview Quick Revision

> The second foundation interviewers test (after Linux). ~45 minutes alongside Days 1–4.

## Daily workflow (know cold)

```bash
git clone <url>                 # get a repo
git status                      # what changed?
git checkout -b feature/login   # new branch (modern: git switch -c feature/login)
# edit files...
git add .                       # stage (git add <file> for one file)
git commit -m "feat: add login page"   # conventional-ish message
git push -u origin feature/login     # first push sets upstream
git pull                         # fetch + merge remote into current branch
git log --oneline -10            # compact history
git diff                         # unstaged changes;  git diff --staged = staged
```

## Branching concepts

- **Branch** = movable pointer to a commit. **HEAD** = current branch tip.
- **main** protected in teams: PRs + reviews + CI checks before merge (ties to Day-12 branch policies).
- **Merge:** creates a merge commit preserving history — safe, default for shared branches.
- **Rebase:** replays your commits onto a new base — linear history, **rewrites hashes: never rebase shared/pushed branches others use**.
- **Fast-forward:** branch tip just moves when no divergence.

## Rescue & power commands (interview favourites)

```bash
git stash push -m "wip"          # park unfinished work
git stash list / pop / apply     # restore it later
git cherry-pick <sha>            # copy one commit onto current branch
git revert <sha>                 # NEW inverse commit (safe for shared history)
git reset --soft HEAD~1          # undo commit, keep changes staged
git reset --hard HEAD~1          # undo commit AND changes (destructive!)
git reflog                       # every HEAD move — your safety net
git branch -a                    # all branches (local+remote)
git fetch                        # download refs, does NOT merge (vs pull = fetch+merge)
```

## Merge conflicts — the calm workflow

```bash
git merge feature/login
# CONFLICT in file.tsx  -> open it, find <<<<<<< ======= >>>>>>> markers
# edit to the correct combined version, delete markers
git add file.tsx
git commit                      # completes the merge
# abort anytime:  git merge --abort
```

## Top Git interview Q&A (rapid-fire)

1. **Git vs GitHub?** Git = distributed VCS (local object store). GitHub = hosted remote + collaboration (PRs, Actions). Git works fully offline.
2. **`git pull` vs `fetch`?** Pull = fetch + merge into current branch. Fetch = download only, no working-tree change — safer default.
3. **Merge vs rebase?** Merge preserves true history (merge commit). Rebase rewrites linear history — great for feature branches, forbidden on shared branches.
4. **revert vs reset?** `revert` adds an inverse commit (safe, shared). `reset --hard` rewrites history/destroys commits (local-only emergency).
5. **`add` stages what?** Snapshots into the **index** (staging area) — commit records the index, not the working tree.
6. **Detached HEAD?** HEAD points at a commit, not a branch — commits made here are orphaned unless you branch immediately (`git switch -c rescue`).
7. **`.gitignore` purpose?** Exclude build outputs/secrets (`target/`, `.env`, `*.pem`) from tracking. If a secret was committed, rotate it — removing from HEAD isn't enough (history retains it).
8. **How do pipelines use Git?** Checkout exact commit SHA, PR triggers (Days 4/12), branch policies gate merges to main — immutability from commit → artifact.

## Self-check
- [ ] I can do feature-branch → commit → PR flow without notes
- [ ] Merge-vs-rebase + revert-vs-reset answered in one breath each
- [ ] I resolved (or simulated) a conflict and completed a merge
- [ ] I know `stash`, `cherry-pick`, `reflog` and when each saves you
