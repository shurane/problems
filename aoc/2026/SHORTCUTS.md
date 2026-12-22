# Clojure + Neovim Shortcuts (`<leader>` / `<localleader>` = `,`)

## Conjure: Evaluate & REPL
- `,ee` -> Evaluate form under cursor
- `,er` -> Evaluate outermost top-level (root) form
- `,eb` -> Evaluate entire buffer
- `,enb` -> Clear Conjure log and evaluate entire buffer
- `,ef` -> Evaluate saved file from disk
- `,ew` -> Evaluate word/symbol under cursor
- `,ei` -> Interrupt running evaluation
- `,cf` -> Connect / reconnect to `.nrepl-port`
- `,rr` -> Refresh changed namespaces on disk (`lib/`) via `cider-nrepl`
- `:ConjureConnect host:port` -> Connect to remote/tunneled nREPL
- `:ConjureSchool` -> Interactive Conjure tutorial

## Conjure: Log & Inspect
- `,lv` -> Toggle Conjure log in vertical split
- `,ls` -> Toggle Conjure log in horizontal split
- `,lt` -> Open Conjure log in full-screen tab
- `,lr` -> Clear (soft-reset) Conjure log contents
- `,lR` -> Hard-reset & close Conjure log
- `,lq` -> Close open Conjure log windows
- `,K` -> Lookup docstring in live REPL (prints to Conjure log)
- `:cdoc <fn>` -> Open & focus Clojure doc in Conjure log split (with `<Tab>` completion)
- `,vs` -> View source of function under cursor in Conjure log
- `,ve` -> View full stacktrace of last exception in Conjure log
- `,x1` -> `macroexpand-1` form under cursor
- `,xr` -> `macroexpand` form under cursor

## Paredit & Parinfer: Slurp, Barf, Drag & Auto-Parens
- `<Tab>` / `<S-Tab>` -> (Insert mode, Parinfer) Indent / un-indent line and move trailing `)` parens to match
- `,tp` -> Toggle Parinfer on/off in current buffer
- `>)` -> Slurp right: pull next item inside `)` — `(a) b` -> `(a b)`
- `<)` -> Barf right: push last item outside `)` — `(a b)` -> `(a) b`
- `<(` -> Slurp left: pull previous item inside `(` — `a (b)` -> `(a b)`
- `>(` -> Barf left: push first item outside `(` — `(a b)` -> `a (b)`
- `>e` / `<e` -> Drag element under cursor right / left (keeps map/`let` pairs together)
- `>f` / `<f` -> Drag enclosing `(...)` form forward / backward
- `>p` / `<p` -> Drag key-value pair forward / backward
- `,o` -> Raise form: replace parent form with current `(...)` form
- `,O` -> Raise element: replace parent form with element under cursor
- `,@` -> Splice (unwrap): strip outer parens around current form

## Paredit + Surround: Text Objects, Motions & Wrapping
- `ysaf)` -> Wrap current `(...)` form in new parens (`]` for `[...]`, `}` for `{...}`)
- `ysae)` -> Wrap current single element in new parens
- `S)` -> (Visual mode) Wrap highlighted lines/forms in `(...)`
- `cs)]` -> Change surrounding `(...)` to `[...]`
- `ds)` -> Delete surrounding `(...)`
- `af` / `if` -> Text object: around / inside `(...)` form (use with `d`, `c`, `y`, `v`)
- `aF` / `iF` -> Text object: around / inside top-level root form
- `ae` / `ie` -> Text object: around / inside single element
- `W` / `B` / `E` -> Move forward / backward by S-expression elements
- `(` / `)` -> Jump to start / end of parent form

## LSP, Formatting, Comments & Diagnostics (`clojure-lsp` / Trouble)
- `K` -> Hover docstring popup (`K` again to focus & scroll)
- `gd` -> Go to definition
- `gr` -> Find LSP references
- `,fr` -> Find LSP references in the fzf-lua picker
- `,rn` -> Rename symbol across project
- `,ca` -> Code actions / refactorings (`thread-first/last`, `introduce-let`, `extract-function`, `cycle-coll`)
- `,=` -> Format buffer (`cljfmt`)
- `,cc` / `,cu` -> Comment / uncomment line or visual selection (`;;`)
- `,xx` / `,xX` -> Toggle Trouble workspace / buffer diagnostics
- `,td` -> Toggle inline diagnostic virtual text
- `[d` / `]d` -> Jump to previous / next diagnostic
