import { ColumnDef } from '../types';

export class FormulaEvaluator {
  /**
   * Evaluates a row-level formula using the row's values map and column definitions.
   * e.g., "[Price] * [Quantity]" or "IF([Quantity] > 10, [Price] * 0.9, [Price])"
   */
  static evaluate(
    formula: string,
    rowValues: Record<string, string>,
    columns: ColumnDef[],
    allRows?: Record<string, string>[]
  ): string {
    if (!formula || !formula.trim()) return '';

    try {
      let expr = formula.trim();

      // Handle IF formula: IF(condition, true_val, false_val)
      if (expr.toUpperCase().startsWith('IF(') && expr.endsWith(')')) {
        return this.evaluateIf(expr, rowValues, columns);
      }

      // Handle COUNTIF, SUMIF on entire dataset if provided
      if (expr.toUpperCase().startsWith('SUMIF(') && allRows) {
        return this.evaluateSumIf(expr, columns, allRows);
      }
      if (expr.toUpperCase().startsWith('COUNTIF(') && allRows) {
        return this.evaluateCountIf(expr, columns, allRows);
      }

      // Substitute [ColumnName] or [ColumnId] with row's numeric or raw values
      for (const col of columns) {
        const rawVal = rowValues[col.id] ?? '';
        const numVal = this.parseNumber(rawVal);

        // Replace by name: [Column Name]
        const escapedName = col.name.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        expr = expr.replace(new RegExp(`\\[${escapedName}\\]`, 'gi'), String(numVal));

        // Replace by id: [col_id]
        const escapedId = col.id.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        expr = expr.replace(new RegExp(`\\[${escapedId}\\]`, 'gi'), String(numVal));
      }

      // Any remaining unknown brackets become 0
      expr = expr.replace(/\[[^\]]+\]/g, '0');

      const result = this.evaluateMathExpression(expr);
      if (isNaN(result) || !isFinite(result)) {
        return '#ERR';
      }

      if (Number.isInteger(result)) {
        return String(result);
      }
      return result.toFixed(2);
    } catch {
      return '#ERR';
    }
  }

  static parseNumber(value: string | number): number {
    if (value === null || value === undefined) return 0;
    if (typeof value === 'number') return value;
    const clean = value.replace(/[^0-9.-]/g, '');
    const num = parseFloat(clean);
    return isNaN(num) ? 0 : num;
  }

  /**
   * Evaluates IF condition: IF(A > B, val1, val2)
   */
  private static evaluateIf(
    expr: string,
    rowValues: Record<string, string>,
    columns: ColumnDef[]
  ): string {
    const inner = expr.slice(3, -1).trim();
    const args = this.splitArgs(inner);
    if (args.length < 2) return '#ERR';

    const condition = args[0];
    const trueVal = args[1];
    const falseVal = args[2] ?? '0';

    const condResult = this.evaluateCondition(condition, rowValues, columns);
    const targetExpr = condResult ? trueVal : falseVal;
    return this.evaluate(targetExpr, rowValues, columns);
  }

  private static evaluateCondition(
    condition: string,
    rowValues: Record<string, string>,
    columns: ColumnDef[]
  ): boolean {
    let expr = condition;
    for (const col of columns) {
      const rawVal = rowValues[col.id] ?? '';
      const numVal = this.parseNumber(rawVal);
      const escapedName = col.name.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
      expr = expr.replace(new RegExp(`\\[${escapedName}\\]`, 'gi'), String(numVal));
      expr = expr.replace(new RegExp(`\\[${col.id}\\]`, 'gi'), String(numVal));
    }

    if (expr.includes('>=')) {
      const [l, r] = expr.split('>=').map((s) => this.evaluateMathExpression(s.trim()));
      return l >= r;
    }
    if (expr.includes('<=')) {
      const [l, r] = expr.split('<=').map((s) => this.evaluateMathExpression(s.trim()));
      return l <= r;
    }
    if (expr.includes('!=')) {
      const [l, r] = expr.split('!=').map((s) => this.evaluateMathExpression(s.trim()));
      return l !== r;
    }
    if (expr.includes('==') || expr.includes('=')) {
      const [l, r] = expr.split(/==?/).map((s) => this.evaluateMathExpression(s.trim()));
      return l === r;
    }
    if (expr.includes('>')) {
      const [l, r] = expr.split('>').map((s) => this.evaluateMathExpression(s.trim()));
      return l > r;
    }
    if (expr.includes('<')) {
      const [l, r] = expr.split('<').map((s) => this.evaluateMathExpression(s.trim()));
      return l < r;
    }
    return this.evaluateMathExpression(expr) > 0;
  }

  private static evaluateSumIf(
    expr: string,
    columns: ColumnDef[],
    allRows: Record<string, string>[]
  ): string {
    const inner = expr.slice(6, -1).trim();
    const args = this.splitArgs(inner);
    if (args.length < 2) return '#ERR';

    const colName = args[0].replace(/[\[\]]/g, '').trim();
    const condition = args[1].trim();
    const targetCol = columns.find(
      (c) => c.name.toLowerCase() === colName.toLowerCase() || c.id === colName
    );
    if (!targetCol) return '0';

    let total = 0;
    for (const row of allRows) {
      const val = this.parseNumber(row[targetCol.id]);
      if (this.matchesCondition(val, condition)) {
        total += val;
      }
    }
    return total.toFixed(2);
  }

  private static evaluateCountIf(
    expr: string,
    columns: ColumnDef[],
    allRows: Record<string, string>[]
  ): string {
    const inner = expr.slice(8, -1).trim();
    const args = this.splitArgs(inner);
    if (args.length < 2) return '#ERR';

    const colName = args[0].replace(/[\[\]]/g, '').trim();
    const condition = args[1].trim();
    const targetCol = columns.find(
      (c) => c.name.toLowerCase() === colName.toLowerCase() || c.id === colName
    );
    if (!targetCol) return '0';

    let count = 0;
    for (const row of allRows) {
      const val = this.parseNumber(row[targetCol.id]);
      if (this.matchesCondition(val, condition)) {
        count++;
      }
    }
    return String(count);
  }

  private static matchesCondition(val: number, cond: string): boolean {
    const clean = cond.replace(/['"]/g, '').trim();
    if (clean.startsWith('>=')) return val >= parseFloat(clean.slice(2));
    if (clean.startsWith('<=')) return val <= parseFloat(clean.slice(2));
    if (clean.startsWith('>')) return val > parseFloat(clean.slice(1));
    if (clean.startsWith('<')) return val < parseFloat(clean.slice(1));
    if (clean.startsWith('=')) return val === parseFloat(clean.slice(1));
    const target = parseFloat(clean);
    return isNaN(target) ? false : val === target;
  }

  private static splitArgs(str: string): string[] {
    const args: string[] = [];
    let current = '';
    let depth = 0;
    for (let i = 0; i < str.length; i++) {
      const ch = str[i];
      if (ch === '(') depth++;
      else if (ch === ')') depth--;
      else if (ch === ',' && depth === 0) {
        args.push(current.trim());
        current = '';
        continue;
      }
      current += ch;
    }
    if (current.trim()) args.push(current.trim());
    return args;
  }

  /**
   * Shunting-yard based math expression evaluator
   */
  static evaluateMathExpression(expression: string): number {
    const tokens = this.tokenize(expression.trim());
    if (tokens.length === 0) return 0;
    return this.parseExpression(tokens);
  }

  private static tokenize(expr: string): string[] {
    const tokens: string[] = [];
    let i = 0;
    const len = expr.length;

    while (i < len) {
      const c = expr[i];
      if (/\s/.test(c)) {
        i++;
      } else if ('+-*/^%(),'.includes(c)) {
        tokens.push(c);
        i++;
      } else if (/[0-9.]/.test(c)) {
        let num = '';
        while (i < len && /[0-9.]/.test(expr[i])) {
          num += expr[i];
          i++;
        }
        tokens.push(num);
      } else if (/[a-zA-Z_]/.test(c)) {
        let word = '';
        while (i < len && /[a-zA-Z0-9_]/.test(expr[i])) {
          word += expr[i];
          i++;
        }
        tokens.push(word.toUpperCase());
      } else {
        i++;
      }
    }
    return tokens;
  }

  private static parseExpression(tokens: string[]): number {
    const postfix: string[] = [];
    const ops: string[] = [];

    let prevToken: string | null = null;
    for (const token of tokens) {
      if (!isNaN(Number(token))) {
        postfix.push(token);
      } else if (this.isFunction(token)) {
        ops.push(token);
      } else if (token === ',') {
        while (ops.length > 0 && ops[ops.length - 1] !== '(') {
          postfix.push(ops.pop()!);
        }
      } else if (token === '(') {
        ops.push(token);
      } else if (token === ')') {
        while (ops.length > 0 && ops[ops.length - 1] !== '(') {
          postfix.push(ops.pop()!);
        }
        if (ops.length > 0 && ops[ops.length - 1] === '(') {
          ops.pop();
        }
        if (ops.length > 0 && this.isFunction(ops[ops.length - 1])) {
          postfix.push(ops.pop()!);
        }
      } else if (this.isOperator(token)) {
        const isUnary =
          token === '-' &&
          (prevToken === null ||
            prevToken === '(' ||
            prevToken === ',' ||
            this.isOperator(prevToken));
        const op = isUnary ? 'NEG' : token;

        while (
          ops.length > 0 &&
          this.precedence(ops[ops.length - 1]) >= this.precedence(op)
        ) {
          postfix.push(ops.pop()!);
        }
        ops.push(op);
      }
      prevToken = token;
    }

    while (ops.length > 0) {
      postfix.push(ops.pop()!);
    }

    // Evaluate postfix
    const stack: number[] = [];
    for (const item of postfix) {
      if (!isNaN(Number(item))) {
        stack.push(Number(item));
      } else if (item === 'NEG') {
        const val = stack.length > 0 ? stack.pop()! : 0;
        stack.push(-val);
      } else if (this.isOperator(item)) {
        const b = stack.length > 0 ? stack.pop()! : 0;
        const a = stack.length > 0 ? stack.pop()! : 0;
        let res = 0;
        switch (item) {
          case '+':
            res = a + b;
            break;
          case '-':
            res = a - b;
            break;
          case '*':
            res = a * b;
            break;
          case '/':
            res = b !== 0 ? a / b : 0;
            break;
          case '^':
            res = Math.pow(a, b);
            break;
          case '%':
            res = a % b;
            break;
        }
        stack.push(res);
      } else if (this.isFunction(item)) {
        const b = stack.length > 0 ? stack.pop()! : 0;
        const a = stack.length > 0 ? stack.pop()! : 0;
        let res = b;
        switch (item) {
          case 'SUM':
            res = a + b;
            break;
          case 'AVG':
          case 'AVERAGE':
            res = (a + b) / 2;
            break;
          case 'MIN':
            res = Math.min(a, b);
            break;
          case 'MAX':
            res = Math.max(a, b);
            break;
          case 'ROUND':
            res = Math.round(b);
            break;
          case 'ABS':
            res = Math.abs(b);
            break;
        }
        stack.push(res);
      }
    }

    return stack.length > 0 ? stack.pop()! : 0;
  }

  private static isOperator(t: string): boolean {
    return ['+', '-', '*', '/', '^', '%', 'NEG'].includes(t);
  }

  private static isFunction(t: string): boolean {
    return ['SUM', 'AVG', 'AVERAGE', 'MIN', 'MAX', 'ROUND', 'ABS'].includes(t);
  }

  private static precedence(op: string): number {
    switch (op) {
      case 'NEG':
        return 4;
      case '^':
        return 3;
      case '*':
      case '/':
      case '%':
        return 2;
      case '+':
      case '-':
        return 1;
      case 'SUM':
      case 'AVG':
      case 'AVERAGE':
      case 'MIN':
      case 'MAX':
      case 'ROUND':
      case 'ABS':
        return 0;
      default:
        return 0;
    }
  }
}
