I have prepared a README based on the uploaded `Code.java` file. It outlines the program's actual capabilities, the structure of the test files, instructions for running the program, and the supported Markdown syntax. I have also included placeholders for links to a presentation and a video.

# Markdown to HTML Converter

A Java-based program for converting Markdown (`.md`) documents into HTML (`.html`).

The converter reads Markdown files, identifies supported markup elements, and generates an HTML document containing the corresponding tags.

## Features

The program supports the following Markdown elements:

- **Headings** — levels 1 through 6 (`#` – `######`).
- **Unordered lists** — items beginning with `-` or `*`.
- **Blockquotes** — lines beginning with `>`.
- **Horizontal rules** — `---`.
- **Code blocks** — text enclosed in triple backticks.
- **Paragraphs** — sequences of standard text lines.
- **Bold text** — `**text**`.
- *Italic text* — `*text*`.
- `Inline code` — `` `code` ``.
- **Links** — `[title](url)`.

The program also handles the escaping of special HTML characters: `&`, `<`, and `>`. This ensures that text is displayed correctly rather than being interpreted as HTML markup.

## Technologies Used

- Java
- `ArrayList` for storing lines from the source and output documents.
- `BufferedReader` for reading files.
- `BufferedWriter` for writing HTML files.
- `StringBuilder` for constructing text blocks.

## Project Structure

The program is designed to process 10 test documents. ```
project/
├── src/
│   └── Code.java
│
└── tests/
├── test_01/
│   ├── input.md
│   └── output.html
├── test_02/
│   ├── input.md
│   └── output.html
├── ...
└── test_10/
├── input.md
└── output.html
```

Each test is contained in its own separate folder:

- `input.md` — the source Markdown document.
- `output.html` — the result of the conversion.

## How the program works

1. The program iterates through the tests sequentially, from the first to the tenth.
2. It reads the contents of the `input.md` file.
3. It analyzes the lines to identify the types of Markdown elements.
4. It converts the identified elements into their corresponding HTML tags.
5. It constructs a complete HTML document.
6. It saves the result to an `output.html` file.

If the source file cannot be opened, the program displays an error message and proceeds to the next test.

## Conversion examples

### Headings

Markdown:

```
# Main heading
## Subheading
```

HTML:

```
<h1>Main heading</h1>
<h2>Subheading</h2>
```

### Unordered list

Markdown:

```
- First item
- Second item
- Third item
```

HTML:

```
<ul>
<li>First item</li>
<li>Second item</li>
<li>Third item</li>
</ul>
```

### Blockquote

Markdown:

```
> This is an example of a blockquote.
> The second line of the blockquote.
```

HTML:

```
<blockquote><p>This is an example of a blockquote.
``` The second line of the quote.</p></blockquote>
```

### Text Formatting

Markdown:

```
**Bold text**
*Italic text*
`Code snippet`
[Google](https://google.com)
```

HTML:

```
<strong>Bold text</strong>
<em>Italic text</em>
<code>Code snippet</code>
<a href="https://google.com">Google</a>
```

## Running the Project

To run the project, you must have Java version 11 or higher installed.

1. Clone the repository:

```
git clone <repository-url>
```

2. Navigate to the project folder:

```
cd <project-folder>
```

3. Ensure that the test files are located in the `tests` folder and follow the correct structure.
4. Compile the program:

```
javac Code.java
```

5. Run the program:

```
java Code
```

Once the program has finished executing, the conversion results will appear in `output.html` files located within the respective test folders.

## Implementation Details

- Processing is performed sequentially for ten test files.
- The HTML document is automatically assigned a basic structure: `DOCTYPE`, `html`, `head`, and `body`.
- Empty lines are skipped during processing.
- Consecutive lines belonging to the same paragraph are combined into a single HTML element.
- The content of code blocks is escaped so that HTML characters are displayed as plain text.
- Inline constructs that are unclosed or incorrectly formatted are not converted into their corresponding HTML elements.

## Additional Resources

### Project Presentation

(https://docs.google.com/presentation/d/1cGr1ze82Rj-9FEJmisVFZ_pYU8ZnIlXa/edit?rtpof=true)

### Project Video

[Watch video](https://drive.google.com/drive/folders/1Ritn7dXiHalh4Ppj2EbswO_gGMvm2xAa?hl=ru)


## Author

**Markdown to HTML Converter**

Project developed in Java.
