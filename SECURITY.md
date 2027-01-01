# Security

The plugin is text for coding agents. It contains no program.

- The agent runs your project's tests and app with your rights, as it would without this page. The page tells it to send nothing to real systems, but can't enforce it.
- The simulations have no login. Don't use them on a computer that you share with people you don't trust.
- The folder `.agents/skills/localhost-tests` belongs in your repository. Don't put passwords, real customer data or anything else private into them. Its folder `runs/` holds the logs of your app: git ignores it, and it should stay on your computer.
- The agent cleans these logs: it deletes real logins and proxy settings and hides your user name, and the computer's name in test reports. It can miss something. Look at a run before you share it.

To report a problem, use "Report a vulnerability" on the Security tab of this repository. Please don't open a public issue.
