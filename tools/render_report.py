#!/usr/bin/env python3
"""Render docs/REPORT.md as a polished PDF using ReportLab."""

from __future__ import annotations

import hashlib
import html
import re
from pathlib import Path

# ReportLab passes usedforsecurity to hashlib.md5 on some newer releases. The
# Python/OpenSSL combination used for the assignment does not accept that
# keyword, so remove it while preserving the original digest implementation.
_original_md5 = hashlib.md5


def _md5_compatible(*args, **kwargs):
    kwargs.pop("usedforsecurity", None)
    return _original_md5(*args, **kwargs)


hashlib.md5 = _md5_compatible

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import (
    BaseDocTemplate,
    Flowable,
    Frame,
    KeepTogether,
    PageBreak,
    PageTemplate,
    Paragraph,
    Preformatted,
    Spacer,
    Table,
    TableStyle,
)

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "docs" / "REPORT.md"
OUTPUT = ROOT / "docs" / "REPORT.pdf"

PAGE_WIDTH, PAGE_HEIGHT = A4
LEFT = 22 * mm
RIGHT = 22 * mm
TOP = 24 * mm
BOTTOM = 20 * mm
CONTENT_WIDTH = PAGE_WIDTH - LEFT - RIGHT

NAVY = colors.HexColor("#17365D")
TEAL = colors.HexColor("#2B7A78")
BLUE = colors.HexColor("#2F5D8A")
PALE = colors.HexColor("#EEF3F7")
MID_GREY = colors.HexColor("#667085")
LIGHT_GREY = colors.HexColor("#D9E2EC")
TEXT = colors.HexColor("#20242A")


class Rule(Flowable):
    def __init__(self, width: float, color=TEAL, thickness: float = 1.2):
        super().__init__()
        self.width = width
        self.color = color
        self.thickness = thickness

    def wrap(self, avail_width, avail_height):
        return self.width, self.thickness + 3

    def draw(self):
        self.canv.setStrokeColor(self.color)
        self.canv.setLineWidth(self.thickness)
        self.canv.line(0, 1, self.width, 1)


def styles():
    base = getSampleStyleSheet()
    return {
        "body": ParagraphStyle(
            "Body",
            parent=base["BodyText"],
            fontName="Times-Roman",
            fontSize=10.4,
            leading=14.2,
            textColor=TEXT,
            spaceAfter=7,
            alignment=TA_LEFT,
            allowWidows=0,
            allowOrphans=0,
        ),
        "h1": ParagraphStyle(
            "H1",
            parent=base["Heading1"],
            fontName="Helvetica-Bold",
            fontSize=18,
            leading=22,
            textColor=NAVY,
            spaceBefore=12,
            spaceAfter=8,
            keepWithNext=True,
        ),
        "h2": ParagraphStyle(
            "H2",
            parent=base["Heading2"],
            fontName="Helvetica-Bold",
            fontSize=13.2,
            leading=16,
            textColor=NAVY,
            spaceBefore=14,
            spaceAfter=6,
            keepWithNext=True,
        ),
        "h3": ParagraphStyle(
            "H3",
            parent=base["Heading3"],
            fontName="Helvetica-Bold",
            fontSize=11,
            leading=14,
            textColor=TEAL,
            spaceBefore=10,
            spaceAfter=4,
            keepWithNext=True,
        ),
        "bullet": ParagraphStyle(
            "Bullet",
            parent=base["BodyText"],
            fontName="Times-Roman",
            fontSize=10.2,
            leading=13.6,
            leftIndent=12,
            firstLineIndent=-8,
            textColor=TEXT,
            spaceAfter=3,
        ),
        "table": ParagraphStyle(
            "Table",
            parent=base["BodyText"],
            fontName="Times-Roman",
            fontSize=8.7,
            leading=11.2,
            textColor=TEXT,
        ),
        "table_head": ParagraphStyle(
            "TableHead",
            parent=base["BodyText"],
            fontName="Helvetica-Bold",
            fontSize=8.7,
            leading=11.2,
            textColor=colors.white,
        ),
        "code": ParagraphStyle(
            "Code",
            parent=base["Code"],
            fontName="Courier",
            fontSize=8.4,
            leading=11,
            leftIndent=8,
            rightIndent=8,
            backColor=colors.HexColor("#F4F6F8"),
            borderColor=LIGHT_GREY,
            borderWidth=0.6,
            borderPadding=7,
            spaceBefore=4,
            spaceAfter=8,
        ),
    }


def inline_markup(text: str) -> str:
    value = html.escape(text, quote=False)
    value = re.sub(r"`([^`]+)`", r'<font name="Courier" color="#244A68">\1</font>', value)
    value = re.sub(r"\*\*([^*]+)\*\*", r"<b>\1</b>", value)
    value = re.sub(
        r"(https://[^\s<]+)",
        lambda m: f'<link href="{m.group(1)}" color="#2F5D8A">{m.group(1)}</link>',
        value,
    )
    return value


def parse_table(lines: list[str], body_style, head_style):
    rows = []
    for index, line in enumerate(lines):
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if index == 1 and all(re.fullmatch(r":?-{3,}:?", cell) for cell in cells):
            continue
        rows.append(cells)
    if not rows:
        return Spacer(1, 1)
    columns = max(len(row) for row in rows)
    if columns == 2:
        widths = [42 * mm, CONTENT_WIDTH - 42 * mm]
    elif columns == 3:
        widths = [34 * mm, 49 * mm, CONTENT_WIDTH - 83 * mm]
    else:
        widths = [CONTENT_WIDTH / columns] * columns
    data = []
    for row_index, row in enumerate(rows):
        row += [""] * (columns - len(row))
        style = head_style if row_index == 0 else body_style
        data.append([Paragraph(inline_markup(cell), style) for cell in row])
    table = Table(data, colWidths=widths, repeatRows=1, hAlign="LEFT")
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), NAVY),
                ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
                ("GRID", (0, 0), (-1, -1), 0.45, LIGHT_GREY),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 5),
                ("RIGHTPADDING", (0, 0), (-1, -1), 5),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, PALE]),
            ]
        )
    )
    return table


def build_story(markdown: str, style_map):
    lines = markdown.splitlines()
    story = []
    paragraph: list[str] = []
    bullets: list[str] = []
    code: list[str] = []
    table_lines: list[str] = []
    in_code = False
    skipped_title = False

    def flush_paragraph():
        nonlocal paragraph
        if paragraph:
            story.append(Paragraph(inline_markup(" ".join(part.strip() for part in paragraph)), style_map["body"]))
            paragraph = []

    def flush_bullets():
        nonlocal bullets
        if bullets:
            bullet_flowables = []
            for item in bullets:
                bullet_flowables.append(Paragraph(f"&#8226;&nbsp;&nbsp;{inline_markup(item)}", style_map["bullet"]))
            if len(bullet_flowables) <= 4:
                story.append(KeepTogether(bullet_flowables))
            else:
                story.extend(bullet_flowables)
            bullets = []

    def flush_code():
        nonlocal code
        if code:
            story.append(Preformatted("\n".join(code), style_map["code"], maxLineLength=96))
            code = []

    def flush_table():
        nonlocal table_lines
        if table_lines:
            story.append(Spacer(1, 3))
            story.append(parse_table(table_lines, style_map["table"], style_map["table_head"]))
            story.append(Spacer(1, 8))
            table_lines = []

    for line in lines:
        if line.startswith("```"):
            flush_paragraph()
            flush_bullets()
            flush_table()
            if in_code:
                flush_code()
                in_code = False
            else:
                in_code = True
            continue
        if in_code:
            code.append(line)
            continue
        if line.strip().startswith("|"):
            flush_paragraph()
            flush_bullets()
            table_lines.append(line)
            continue
        flush_table()
        if line.startswith("# ") and not skipped_title:
            skipped_title = True
            continue
        if line.startswith("## "):
            flush_paragraph()
            flush_bullets()
            if line[3:].startswith("Appendix A:") or line[3:].startswith("8. Submission links"):
                story.append(PageBreak())
            story.append(Paragraph(inline_markup(line[3:]), style_map["h1"]))
            story.append(Rule(CONTENT_WIDTH, TEAL, 1.0))
            story.append(Spacer(1, 4))
            continue
        if line.startswith("### "):
            flush_paragraph()
            flush_bullets()
            story.append(Paragraph(inline_markup(line[4:]), style_map["h2"]))
            continue
        if line.startswith("- "):
            flush_paragraph()
            bullets.append(line[2:].strip())
            continue
        if not line.strip():
            flush_paragraph()
            flush_bullets()
            continue
        flush_bullets()
        paragraph.append(line)

    flush_paragraph()
    flush_bullets()
    flush_code()
    flush_table()
    return story


def cover(style_map):
    title_style = ParagraphStyle(
        "CoverTitle",
        fontName="Helvetica-Bold",
        fontSize=30,
        leading=35,
        textColor=colors.white,
        alignment=TA_LEFT,
        spaceAfter=9,
    )
    subtitle_style = ParagraphStyle(
        "CoverSubtitle",
        fontName="Helvetica",
        fontSize=14,
        leading=18,
        textColor=colors.HexColor("#D9F2F0"),
        alignment=TA_LEFT,
    )
    meta_style = ParagraphStyle(
        "CoverMeta",
        fontName="Helvetica",
        fontSize=10.5,
        leading=16,
        textColor=TEXT,
        alignment=TA_LEFT,
    )
    cover_table = Table(
        [[Paragraph("Reading List CLI", title_style)], [Paragraph("Individual assignment report", subtitle_style)]],
        colWidths=[CONTENT_WIDTH],
        rowHeights=[48, 28],
    )
    cover_table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, -1), NAVY),
                ("LEFTPADDING", (0, 0), (-1, -1), 18),
                ("RIGHTPADDING", (0, 0), (-1, -1), 18),
                ("TOPPADDING", (0, 0), (-1, -1), 12),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
            ]
        )
    )
    details = [
        ["Student", "Han-Wentao"],
        ["Module", "Software Development Tools"],
        ["Assignment", "Individual major assignment 1"],
        ["Version", "1.0.2"],
        ["Date", "4 December 2026"],
        ["Repository", "https://github.com/Han-Wentao/sd-tools-reading-list"],
        ["Final tag", "v1.0.2"],
        ["Release", "https://github.com/Han-Wentao/sd-tools-reading-list/releases/tag/v1.0.2"],
    ]
    detail_data = [[Paragraph(f"<b>{label}</b>", meta_style), Paragraph(inline_markup(value), meta_style)] for label, value in details]
    detail_table = Table(detail_data, colWidths=[32 * mm, CONTENT_WIDTH - 32 * mm], hAlign="LEFT")
    detail_table.setStyle(
        TableStyle(
            [
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LINEBELOW", (0, 0), (-1, -1), 0.35, LIGHT_GREY),
                ("TOPPADDING", (0, 0), (-1, -1), 7),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 7),
            ]
        )
    )
    return [
        Spacer(1, 35 * mm),
        cover_table,
        Spacer(1, 16 * mm),
        detail_table,
        Spacer(1, 16 * mm),
        Paragraph(
            "A Kotlin command-line reading-list manager delivered through a reproducible Gradle build, automated tests, static analysis, coverage enforcement and reviewed pull requests.",
            style_map["body"],
        ),
        PageBreak(),
    ]


def draw_page(canvas, doc):
    canvas.saveState()
    if doc.page > 1:
        canvas.setStrokeColor(LIGHT_GREY)
        canvas.setLineWidth(0.5)
        canvas.line(LEFT, PAGE_HEIGHT - 15 * mm, PAGE_WIDTH - RIGHT, PAGE_HEIGHT - 15 * mm)
        canvas.setFont("Helvetica", 8)
        canvas.setFillColor(MID_GREY)
        canvas.drawString(LEFT, PAGE_HEIGHT - 12 * mm, "READING LIST CLI  |  ASSIGNMENT REPORT")
        canvas.drawRightString(PAGE_WIDTH - RIGHT, PAGE_HEIGHT - 12 * mm, "SOFTWARE DEVELOPMENT TOOLS")
        canvas.setFont("Helvetica", 8)
        canvas.drawCentredString(PAGE_WIDTH / 2, 10 * mm, f"Page {doc.page}")
    canvas.restoreState()


def main():
    markdown = SOURCE.read_text(encoding="utf-8")
    style_map = styles()
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    doc = BaseDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        leftMargin=LEFT,
        rightMargin=RIGHT,
        topMargin=TOP,
        bottomMargin=BOTTOM,
        title="Reading List CLI - Individual Assignment Report",
        author="Han-Wentao",
        subject="Software Development Tools individual assignment 1",
    )
    frame = Frame(LEFT, BOTTOM, CONTENT_WIDTH, PAGE_HEIGHT - TOP - BOTTOM, id="body", showBoundary=0)
    doc.addPageTemplates([PageTemplate(id="main", frames=[frame], onPage=draw_page)])
    story = cover(style_map) + build_story(markdown, style_map)
    doc.build(story)
    print(OUTPUT)


if __name__ == "__main__":
    main()
