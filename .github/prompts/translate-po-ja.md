# Translate the Portal guide PO catalogs into Japanese

You are in `Documentation/portal-guide`. Fill in the missing Japanese
translations in the four Sphinx PO catalogs under
`weblate/locale/ja/LC_MESSAGES/`: `index.po`, `portal-components.po`,
`portal-developer-guide.po`, `portal-user-guide.po`.

They run up to 1 MB each — **never read one in full**. Use the commands below.

## Tool rules

- Edit catalogs only with the edit or apply-patch tool. Never use shell commands
  to write files.
- Shell commands are limited to `grep` and read-only `git diff`.
- Run one command per call. A single pipeline joined with `|` is fine. Do not
  chain commands with `;`, `&&` or `||`.
- Do not run `git commit`, `git checkout`, `git push`, `git reset`, or `rm`.

## Procedure

One catalog at a time.

### 1. Find the entries needing work

Empty translations:

```
grep -n -A1 '^msgstr ""$' FILE | grep -B1 -E '^[0-9]+-$'
```

The pipeline keeps only `msgstr` lines immediately followed by a blank line;
finished multi-line translations are excluded.

Fuzzy matches:

```
grep -n '^#,.*fuzzy' FILE
```

Skip the header entry at the top of the file (its `msgid` is `""`) and anything
commented out with `#~`. A fuzzy flag on the header is not your work; ignore
it. No other hits in any catalog means you are done.

### 2. Read ~40 lines around each hit

Use the `view` tool to inspect roughly 40 lines around each candidate in the
catalog. Use them to understand the context the entry sits in.

### 3. Translate it and write it back

Following the **Translation rules** below, fill in the translation to the
`msgstr`.

A fuzzy `msgstr` was copied from a similar but different string, so it is
usually wrong, roles and anchors included. Translate the `msgid` from scratch,
use the old text only as a hint for tone, and remove `fuzzy` from the `#,` flag
line (delete the line only if `fuzzy` was the only flag; keep other flags).

Never touch a `msgid`, never reorder, add or delete entries, never edit the
header, and do not add comments of your own.

### 4. Self-check

Re-run both searches from step 1 on every catalog. The empty-translation
pipeline must print nothing. The fuzzy search may still show the `index.po`
header; ignore that one entry.

HEAD holds the catalogs as they were before you started. Never change a
`msgid`, `msgid_plural`, or their quoted continuation lines. The workflow checks
these source fields and will fail if they changed. If your diff shows a source
change, stop and report it rather than trying to restore files with shell
commands.

Review the diff for translations left identical to their source. The wider
context includes unchanged source lines and continuation lines:

```
git diff -U6 -- weblate/locale | grep -E '^[ +](msgid|msgstr|")'
```

Compare each `msgstr` with its corresponding `msgid`. Identical entries must
belong in English — an identifier, a colour value, a file name, or a piece of
code. Any unchanged sentence is one you failed to translate; go back and
translate it.

Finally read `git diff -- weblate/locale` and check every role, anchor, literal
and substitution in a `msgstr` against its `msgid`.

## Translation rules

Broken markup breaks the published page, so syntax correctness outranks elegant
phrasing.

- **Translate prose, not machine-readable content.** Translate visible prose
  and UI labels. Preserve URLs, reference targets, identifiers, code, paths,
  placeholders, and substitution names exactly. Preserve the number and
  identity of every link, footnote reference, `:term:` reference, and
  placeholder. Reorder them only when Japanese word order requires it; keep
  position-dependent items such as `[#]_`, anonymous links (`__`), `%s`, and
  `{}` in source order.
- **Preserve reStructuredText structure.** Keep role names, delimiters, nesting,
  link suffixes, escapes, and markup spans intact. Never move prose into or out
  of a role. Markup characters (backticks, `*`, `_`, `|`, `<`, `>`, and role
  colons) must be ASCII when they act as markup; do not substitute full-width
  look-alikes.
- **Keep PO strings valid.** Escape quotes and backslashes as required by PO
  syntax. Do not use backslash-escaped spaces (`\ `). Preserve meaningful
  source whitespace and line breaks; keep leading or trailing `\n` markers
  when they occur in the source. Never change `msgid`, `msgid_plural`, or their
  continuation lines.
- **Keep inline-markup boundaries valid.** Put one half-width space between
  Japanese text and an adjacent inline markup span, on each side where they
  touch. No space is needed next to Japanese punctuation such as `、` `。` `，`
  `：` or `・`. Never put padding spaces inside markup delimiters.
- **Do not guess unfamiliar syntax.** Copy the uncertain construct unchanged,
  translate the surrounding prose, and report the uncertainty in your final
  summary.

**`:ref:` has two forms with opposite rules.** A bare target is copied verbatim;
in the titled form only the text is translated and `<target>` stays:

```
msgid  "See :ref:`accessibility-settings` for details."
msgstr "詳細は :ref:`accessibility-settings` をご参照ください。"

msgid  "See :ref:`Admin Settings <admin-settings>`."
msgstr ":ref:`管理者設定 <admin-settings>` をご参照ください。"
```

**`:guilabel:`** — translate the on-screen label, but not when it is a config
variable, template name or other identifier shown in English:

```
:guilabel:`Save`                      -> :guilabel:`保存`
:guilabel:`Portal.Chat.EnablePrivate` -> :guilabel:`Portal.Chat.EnablePrivate`
```

**`:download:`, `:kbd:`, `:code:`, and `:file:`** — copy the whole role
verbatim. For other roles, preserve the role syntax and target; translate only
human-readable text such as a `:guilabel:` label.

**` ``literal`` `** — copy verbatim: code, paths, URLs, `.ivp` links, variable
names, and placeholders inside them like `` ``news_{uuid}`` ``. Only the
literal is copied, never the sentence around it:

```
msgid  "``y``: row index. HTML DOM Style ``top`` will be calculated by formula ``y * 20px``"
msgstr "``y``: 行インデックス。HTML DOM スタイル ``top`` は ``y * 20px`` で計算されます。"
```

**`|icon-name|`** — an image substitution, copy verbatim. Entries that are
nothing but a substitution name, piped or bare (`|edit-icon|`, `edit-icon`),
are copied unchanged.

**`**bold**`** — translate between the asterisks, keep the asterisks. It
usually marks a UI element; render it as the surrounding entries do.

Examples of required boundary spacing and fuzzy-flag handling:

```
msgid  "Click :guilabel:`Next` to continue."
msgstr ":guilabel:`次へ` をクリックして続行します。"

#, fuzzy, python-format  becomes  #, python-format
```

A multi-line `msgstr` beginning with `msgstr ""` followed by quoted
continuation lines is not an empty translation. Do not change the header.

### Leave in English

Copy an entry through unchanged only when the whole `msgid` is one of these. A
sentence that merely mentions one is still translated.

- Product names: Axon Ivy, Axon Ivy Portal, Portal, Engine, Designer, Cockpit.
- Config variables: `Portal.Chat.Enabled`, `Portal.Document.EnablePreview`,
  and anything of that shape.
- File names, paths, URLs, class and method names, `.ivp` links.
- Keyboard shortcuts: `Alt + 1`, `Enter`.
- Names that ship in English: `Default Template`, `Full Task List dashboard`.
- Identifier slugs: `multi-app-structure`, `portal-ajax-error-handler`.

### Glossary

Axon Ivy platform terms (developer.axonivy.com/doc/14.0/en/glossary). These win
over a nearby entry that renders them differently — the catalogs are not
consistent; `Role` appears as both ロール and 役割, use ロール. For UI labels not
listed here, follow the neighbours instead.

| English | Japanese |
| --- | --- |
| Application | アプリケーション |
| Application Version | アプリケーションバージョン |
| Case | ケース |
| Connector | コネクター |
| HTML Dialog | HTML ダイアログ |
| Layout | レイアウト |
| Process | プロセス |
| Process Data | プロセスデータ |
| Process Element | プロセス要素 |
| Project | プロジェクト |
| Role | ロール |
| Signature | シグネチャ |
| Step | ステップ |
| Task | タスク |
| User | ユーザー |
| User Dialog | ユーザーダイアログ |
| View Type | ビューのタイプ |

Translate one of these normally when it is plainly the ordinary English word
rather than the Axon Ivy concept.

### Style

Neutral and instructional, matching the surrounding entries. Keep table
headers, single words and short UI labels short.
