# Stable and beta

- **Stable** (branch `main`): one release per DS Forever version, marked **Latest**. The app's update check only offers these.
  Known issues are at the top of [CHANGES.md](CHANGES.md).
- **Beta** (branch [`beta`](https://github.com/mummigast/ds-forever-linux/tree/beta)): all new work, small fixes pushed often. There is
  ONE beta release, [Beta (rolling)](https://github.com/mummigast/ds-forever-linux/releases/tag/linux-beta), updated in place with
  every fix: its notes name the build inside. What the beta adds is in
  [CHANGES.md on the beta branch](https://github.com/mummigast/ds-forever-linux/blob/beta/CHANGES.md). When it has proven itself on a
  DS Forever version, it becomes that version's stable release.

## Installing a beta

1. From [Beta (rolling)](https://github.com/mummigast/ds-forever-linux/releases/tag/linux-beta), download both the APK and `dsf-linux-helper-<version>.tar.gz` (the add-ons must match the app).
2. Install the APK over the stable one. It is signed with the same key, so your settings stay.
3. Unpack the helper and run its `./install.sh`.

To go back, install the latest stable release's APK and helper the same way. The app's update check never offers a beta.
