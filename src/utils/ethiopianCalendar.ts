import { EthiopianDate, GregorianDate } from '../types';

export const MONTH_NAMES_EN = [
  'Meskerem',
  'Tikimt',
  'Hidar',
  'Tahsas',
  'Tir',
  'Yakatit',
  'Megabit',
  'Miazia',
  'Ginbot',
  'Sene',
  'Hamle',
  'Nehase',
  'Pagume',
];

export const MONTH_NAMES_AM = [
  'መስከረም',
  'ጥቅምት',
  'ኅዳር',
  'ታኅሣሥ',
  'ጥር',
  'የካቲት',
  'መጋቢት',
  'ሚያዝያ',
  'ግንቦት',
  'ሰኔ',
  'ሐምሌ',
  'ነሐሴ',
  'ጳጉሜ',
];

// JDN of Ethiopian Epoch (Meskerem 1, 1 E.C. = August 29, 8 A.D. Julian)
const ETHIOPIC_EPOCH = 1723856;

export class EthiopianCalendarHelper {
  /**
   * Converts Gregorian Year, Month (1-12), Day (1-31) to Julian Day Number (JDN)
   */
  static gregorianToJdn(year: number, month: number, day: number): number {
    const a = Math.floor((14 - month) / 12);
    const y = year + 4800 - a;
    const m = month + 12 * a - 3;
    return (
      day +
      Math.floor((153 * m + 2) / 5) +
      365 * y +
      Math.floor(y / 4) -
      Math.floor(y / 100) +
      Math.floor(y / 400) -
      32045
    );
  }

  /**
   * Converts JDN to Gregorian (Year, Month 1-12, Day 1-31)
   */
  static jdnToGregorian(jdn: number): GregorianDate {
    const a = jdn + 32044;
    const b = Math.floor((4 * a + 3) / 146097);
    const c = a - Math.floor((146097 * b) / 4);
    const d = Math.floor((4 * c + 3) / 1461);
    const e = c - Math.floor((1461 * d) / 4);
    const m = Math.floor((5 * e + 2) / 153);
    const day = e - Math.floor((153 * m + 2) / 5) + 1;
    const month = m + 3 - 12 * Math.floor(m / 10);
    const year = 100 * b + d - 4800 + Math.floor(m / 10);
    return { year, month, day };
  }

  /**
   * Converts JDN to Ethiopian (Year, Month 1-13, Day 1-30)
   */
  static jdnToEthiopian(jdn: number): EthiopianDate {
    const r = (jdn - ETHIOPIC_EPOCH) % 1461;
    const n = (r % 365) + 365 * Math.floor(r / 1460);
    const year =
      4 * Math.floor((jdn - ETHIOPIC_EPOCH) / 1461) +
      Math.floor(r / 365) -
      Math.floor(r / 1460) +
      1;
    const month = Math.floor(n / 30) + 1;
    const day = (n % 30) + 1;
    return { year, month, day };
  }

  /**
   * Converts Ethiopian (Year, Month 1-13, Day 1-30) to JDN
   */
  static ethiopianToJdn(year: number, month: number, day: number): number {
    return (
      ETHIOPIC_EPOCH +
      365 * (year - 1) +
      Math.floor(year / 4) +
      30 * (month - 1) +
      day -
      1
    );
  }

  /**
   * Converts Gregorian date to Ethiopian date
   */
  static gregorianToEthiopian(year: number, month: number, day: number): EthiopianDate {
    const jdn = this.gregorianToJdn(year, month, day);
    return this.jdnToEthiopian(jdn);
  }

  /**
   * Converts Ethiopian date to Gregorian date
   */
  static ethiopianToGregorian(eYear: number, eMonth: number, eDay: number): GregorianDate {
    const jdn = this.ethiopianToJdn(eYear, eMonth, eDay);
    return this.jdnToGregorian(jdn);
  }

  static isEthiopianLeapYear(year: number): boolean {
    return year % 4 === 3;
  }

  static getDaysInEthiopianMonth(year: number, month: number): number {
    if (month >= 1 && month <= 12) {
      return 30;
    }
    if (month === 13) {
      return this.isEthiopianLeapYear(year) ? 6 : 5;
    }
    return 30;
  }

  static getMonthName(month: number, amharic = false): string {
    const index = Math.max(0, Math.min(12, month - 1));
    return amharic ? MONTH_NAMES_AM[index] : MONTH_NAMES_EN[index];
  }

  static formatEthiopian(
    eYear: number,
    eMonth: number,
    eDay: number,
    format = 'DD/MM/YYYY'
  ): string {
    const monthStr = String(eMonth).padStart(2, '0');
    const dayStr = String(eDay).padStart(2, '0');
    const monthName = this.getMonthName(eMonth, false);

    switch (format) {
      case 'DD/MM/YYYY':
        return `${dayStr}/${monthStr}/${eYear} E.C.`;
      case 'YYYY-MM-DD':
        return `${eYear}-${monthStr}-${dayStr} E.C.`;
      case 'MM/DD/YYYY':
        return `${monthStr}/${dayStr}/${eYear} E.C.`;
      case 'Month DD, YYYY':
        return `${monthName} ${eDay}, ${eYear} E.C.`;
      default:
        return `${dayStr}/${monthStr}/${eYear} E.C.`;
    }
  }

  static getCurrentEthiopianDate(): EthiopianDate {
    const now = new Date();
    return this.gregorianToEthiopian(
      now.getFullYear(),
      now.getMonth() + 1,
      now.getDate()
    );
  }

  /**
   * Parses string dates (ISO or Ethiopian formatted) to standard ISO YYYY-MM-DD
   */
  static parseDateToIso(dateStr: string): string {
    if (!dateStr || !dateStr.trim()) return '';
    const trimmed = dateStr.trim();
    try {
      if (trimmed.includes('E.C.')) {
        const clean = trimmed.replace('E.C.', '').trim();
        const parts = clean.split(/[/-\s]+/);
        if (parts.length >= 3) {
          const y = parseInt(parts[2], 10) || 2016;
          const m = parseInt(parts[1], 10) || 1;
          const d = parseInt(parts[0], 10) || 1;
          const greg = this.ethiopianToGregorian(y, m, d);
          return `${String(greg.year).padStart(4, '0')}-${String(greg.month).padStart(2, '0')}-${String(greg.day).padStart(2, '0')}`;
        }
      }
      return trimmed;
    } catch {
      return dateStr;
    }
  }

  /**
   * Format ISO date string into Ethiopian formatted string
   */
  static isoToEthiopianFormatted(isoDate: string, format = 'DD/MM/YYYY'): string {
    if (!isoDate || !isoDate.trim()) return '';
    if (isoDate.includes('E.C.')) return isoDate;
    try {
      const parts = isoDate.split('-');
      if (parts.length === 3) {
        const y = parseInt(parts[0], 10);
        const m = parseInt(parts[1], 10);
        const d = parseInt(parts[2], 10);
        if (!isNaN(y) && !isNaN(m) && !isNaN(d)) {
          const eth = this.gregorianToEthiopian(y, m, d);
          return this.formatEthiopian(eth.year, eth.month, eth.day, format);
        }
      }
      return isoDate;
    } catch {
      return isoDate;
    }
  }
}
