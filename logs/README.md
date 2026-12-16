# Build logs

One file per workflow: `aistack.md` and `searchmob.md`. Each is rewritten by
its own run, so a build is read here instead of in a phone browser scrolling a
live job.

Each step is truncated to its last 400 lines - the error is in the tail, and the
full log stays in the run. The `warnings` section is the exception: it lists every
compiler warning of the build, so no module's warnings are lost to the truncation.
This branch is a sink: no history in common with
`main`, never merged, nothing committed by hand.
