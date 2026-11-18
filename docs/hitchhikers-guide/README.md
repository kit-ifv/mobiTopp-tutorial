# The Hitchhiker's Guide to mobiTopp – LaTeX sources

This folder contains the LaTeX sources of the guide in two languages and the compiled PDFs:

| File | Content |
|---|---|
| `hitchhikers-guide-mobitopp-de.pdf` | German version (copied here automatically after each successful build) |
| `hitchhikers-guide-mobitopp-en.pdf` | English version (copied here automatically after each successful build) |

```
hitchhikers-guide/
├── shared/
│   ├── ol-softwaremanual.cls   # document class (layout, title page)
│   ├── preamble.tex            # packages, macros, title/version/author, shared by both languages
│   └── images/                 # images, found via \graphicspath (include them by name only)
├── de/                         # German version
│   ├── main.tex                # \documentclass[ngerman]{ol-softwaremanual}, chapter list
│   ├── latexmkrc               # TeX search path, output folder, PDF copy step
│   └── sections/*.tex          # one file per chapter
└── en/                         # English version, same structure as de/
```

Both language versions share the class, preamble and images. The language is set only via the option of
`\documentclass` in `<lang>/main.tex`; `babel` and `cleveref` pick it up from there.

## 1. Install a TeX distribution

Any recent TeX Live (or MiKTeX) works. On Windows, TeX Live can be installed with Chocolatey:

```powershell
choco install texlive
```

The default Chocolatey installation is a small scheme. Install the packages used by the guide with the
TeX Live package manager (in an **admin** shell if TeX Live was installed for all users):

```powershell
tlmgr install latexmk preprint parskip roboto fontaxes mweights sfmath xcolor babel-german hyphen-german babel-english microtype minted fvextra fancyvrb upquote lineno catchfile xstring framed float pgf subfiles import dirtree booktabs makecell siunitx translations todonotes xkeyval cleveref placeins fontawesome menukeys relsize adjustbox collectbox catoptions ltxkeys tcolorbox environ trimspaces pdfcol tikzfill zref threeparttable
```

If a build later fails with ``File `xyz.sty' not found``, find and install the missing package:

```powershell
tlmgr search --global --file /xyz.sty
tlmgr install <package>
```

Additional requirements:

- **Python 3** must be installed and on the `PATH`. Code listings use `minted`, whose helper `latexminted` runs on
  Python. With TeX Live 2026 `latexminted` is allowed by the default (restricted) shell escape, so
  **no `-shell-escape` is needed**.
- **Perl** is required by `latexmk`. TeX Live on Windows ships its own Perl, nothing to install.
- After installing TeX Live, **restart the terminal / IntelliJ** so the updated `PATH` is picked up
  (`where.exe pdflatex` should print `C:\texlive\<year>\bin\windows\pdflatex.exe`).

## 2. Build in IntelliJ (TeXiFy)

1. Install the plugin **TeXiFy IDEA** (*Settings → Plugins → Marketplace*) and restart IntelliJ.
2. Use the shared run configurations **Hitchhiker's Guide (DE)** and **Hitchhiker's Guide (EN)**
   (stored in `.idea/runConfigurations/`, shared via git). They compile `<lang>/main.tex` with Latexmk into
   `out/de` or `out/en` and open the PDF viewer afterwards.

   To create a configuration yourself (*Run → Edit Configurations… → + → LaTeX*):

   | Setting | Value |
   |---|---|
   | Name | e.g. `Hitchhiker's Guide (DE)` |
   | Main file | `docs/hitchhikers-guide/de/main.tex` (or `en/main.tex`) |
   | Compiler | **Latexmk**, compile mode *pdfLaTeX (PDF)* |
   | Output path | `{projectDir}/out/de` (or `out/en`) |

   Do not use plain pdfLaTeX as compiler: the shared class and preamble are only found via `latexmkrc`.
   Alternatively, click the green run icon next to `\begin{document}` in `<lang>/main.tex` and adjust the
   generated configuration.

   Apart from `.idea/runConfigurations/`, the `.idea/` folder is ignored by git.

## 3. Build on the command line

```bash
cd docs/hitchhikers-guide/de     # or en
latexmk -pdf -synctex=1 -interaction=nonstopmode -file-line-error main.tex
```

`latexmk` reads the `latexmkrc` in the language folder, which

- adds `../shared` to the TeX search path (class, preamble, images),
- writes all output to `out/de` or `out/en` in the project root (ignored by git; `minted` caches live there too),
- **copies the finished PDF** to `docs/hitchhikers-guide/hitchhikers-guide-mobitopp-<lang>.pdf` after every
  successful build (also when only LaTeX warnings occur, e.g. undefined references). This copy is the file to
  commit.

`latexmk` runs pdfLaTeX as often as needed for the table of contents and cross references.
`latexmk -c` removes the auxiliary files from the output folder.

## 4. Writing conventions

- One sentence per line (keeps diffs and IDE navigation readable; a single line break is just a space in LaTeX).
- Inline code: `\code{...}`. It may break after `. / : ( = , _ #` and between the words of camelCase names, so long
  identifiers do not run into the margin.
- Code listings: `\begin{listing}...\begin{minted}{kotlin}...\end{minted}\caption{...}\label{listing:...}\end{listing}`.
  Long lines wrap automatically (`breaklines`).
- Links with the URL repeated in a footnote: `\doclink{URL}{text}`.
- Images: put them into `shared/images/` and include them by name, e.g. `\includegraphics{git-bash}`.
- Notes on content that is outdated or not yet verified against the framework are kept as comments starting with
  `% CHECK:`; find them with `grep -n "CHECK" */sections/*.tex`.
- Keep `\label`/`\hypertarget` ids identical in both languages (some ids are German, e.g. `datenformat-ausgabedaten`),
  so the chapters stay in sync.

## 5. Troubleshooting

| Problem | Solution |
|---|---|
| `Cannot run program ".../latexmk"` | `latexmk` is not installed: `tlmgr install latexmk` |
| ``File `xyz.sty' not found`` | install the package, see section 1 |
| ``I can't write on file `main.pdf'`` | the PDF is open in a viewer that locks it (e.g. Adobe Reader); close it or use SumatraPDF / the IntelliJ PDF viewer |
| `File 'ol-softwaremanual.cls' not found` | the build was not started via `latexmk` from the language folder (the `latexmkrc` was not read) |
| `minted` errors about `latexminted` | Python 3 is missing or not on the `PATH` |
| Old content in the PDF | make sure you open `out/<lang>/main.pdf` or the copied `hitchhikers-guide-mobitopp-<lang>.pdf`, not an old file |
