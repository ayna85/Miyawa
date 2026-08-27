import { ColumnDef, RecordItem } from '../types';

export class CsvHelper {
  /**
   * Generates CSV string from columns and records
   */
  static exportToCsv(
    columns: ColumnDef[],
    records: RecordItem[],
    delimiter = ','
  ): string {
    const activeColumns = columns;
    const headerRow = activeColumns.map((col) => this.escapeCsvCell(col.name, delimiter)).join(delimiter);

    const dataRows = records.map((record) => {
      return activeColumns
        .map((col) => {
          const val = record.values[col.id] ?? '';
          return this.escapeCsvCell(val, delimiter);
        })
        .join(delimiter);
    });

    return [headerRow, ...dataRows].join('\r\n');
  }

  /**
   * Triggers download of CSV in browser / web view
   */
  static downloadCsv(filename: string, csvContent: string) {
    const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', filename.endsWith('.csv') ? filename : `${filename}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  }

  /**
   * Parses CSV string into headers and rows
   */
  static parseCsv(csvText: string): { headers: string[]; rows: string[][] } {
    if (!csvText || !csvText.trim()) {
      return { headers: [], rows: [] };
    }

    // Detect delimiter (tab vs semicolon vs comma)
    const firstLine = csvText.split('\n')[0] || '';
    let delimiter = ',';
    if (firstLine.includes('\t') && !firstLine.includes(',')) {
      delimiter = '\t';
    } else if (firstLine.includes(';') && !firstLine.includes(',')) {
      delimiter = ';';
    }

    const lines = this.splitCsvLines(csvText);
    if (lines.length === 0) return { headers: [], rows: [] };

    const parsedLines = lines.map((line) => this.parseCsvLine(line, delimiter));
    const headers = parsedLines[0] || [];
    const rows = parsedLines.slice(1).filter((r) => r.some((c) => c.trim().length > 0));

    return { headers, rows };
  }

  private static escapeCsvCell(cell: string, delimiter: string): string {
    const str = String(cell ?? '');
    if (str.includes(delimiter) || str.includes('"') || str.includes('\n') || str.includes('\r')) {
      return `"${str.replace(/"/g, '""')}"`;
    }
    return str;
  }

  private static splitCsvLines(text: string): string[] {
    const lines: string[] = [];
    let current = '';
    let inQuotes = false;

    for (let i = 0; i < text.length; i++) {
      const ch = text[i];
      if (ch === '"') {
        inQuotes = !inQuotes;
        current += ch;
      } else if ((ch === '\n' || ch === '\r') && !inQuotes) {
        if (ch === '\r' && text[i + 1] === '\n') {
          i++;
        }
        lines.push(current);
        current = '';
      } else {
        current += ch;
      }
    }
    if (current.length > 0) {
      lines.push(current);
    }
    return lines;
  }

  private static parseCsvLine(line: string, delimiter: string): string[] {
    const cells: string[] = [];
    let current = '';
    let inQuotes = false;

    for (let i = 0; i < line.length; i++) {
      const ch = line[i];
      if (ch === '"') {
        if (inQuotes && line[i + 1] === '"') {
          current += '"';
          i++;
        } else {
          inQuotes = !inQuotes;
        }
      } else if (ch === delimiter && !inQuotes) {
        cells.push(current.trim());
        current = '';
      } else {
        current += ch;
      }
    }
    cells.push(current.trim());
    return cells;
  }
}
