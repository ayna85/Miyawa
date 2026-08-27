import React, { useState } from 'react';
import { Calendar as CalendarIcon, ChevronLeft, ChevronRight, Check, X } from 'lucide-react';
import { EthiopianCalendarHelper, MONTH_NAMES_AM, MONTH_NAMES_EN } from '../../utils/ethiopianCalendar';

interface EthiopianDatePickerModalProps {
  isOpen: boolean;
  onClose: () => void;
  initialDateStr?: string; // Formatted Ethiopian date or ISO
  onSelectDate: (formattedDate: string, isoDate: string) => void;
}

export const EthiopianDatePickerModal: React.FC<EthiopianDatePickerModalProps> = ({
  isOpen,
  onClose,
  initialDateStr,
  onSelectDate,
}) => {
  const currentEth = EthiopianCalendarHelper.getCurrentEthiopianDate();

  // Parse initial date or default to today
  const [selectedYear, setSelectedYear] = useState<number>(() => {
    if (initialDateStr && initialDateStr.includes('E.C.')) {
      const parts = initialDateStr.replace('E.C.', '').trim().split(/[/-\s]+/);
      return parseInt(parts[2], 10) || currentEth.year;
    }
    return currentEth.year;
  });

  const [selectedMonth, setSelectedMonth] = useState<number>(() => {
    if (initialDateStr && initialDateStr.includes('E.C.')) {
      const parts = initialDateStr.replace('E.C.', '').trim().split(/[/-\s]+/);
      return parseInt(parts[1], 10) || currentEth.month;
    }
    return currentEth.month;
  });

  const [selectedDay, setSelectedDay] = useState<number>(() => {
    if (initialDateStr && initialDateStr.includes('E.C.')) {
      const parts = initialDateStr.replace('E.C.', '').trim().split(/[/-\s]+/);
      return parseInt(parts[0], 10) || currentEth.day;
    }
    return currentEth.day;
  });

  const [useAmharic, setUseAmharic] = useState<boolean>(true);

  if (!isOpen) return null;

  const daysInMonth = EthiopianCalendarHelper.getDaysInEthiopianMonth(selectedYear, selectedMonth);
  const isLeap = EthiopianCalendarHelper.isEthiopianLeapYear(selectedYear);

  const handleApply = (day = selectedDay) => {
    const validDay = Math.min(day, daysInMonth);
    const formatted = EthiopianCalendarHelper.formatEthiopian(selectedYear, selectedMonth, validDay);
    const greg = EthiopianCalendarHelper.ethiopianToGregorian(selectedYear, selectedMonth, validDay);
    const isoDate = `${String(greg.year).padStart(4, '0')}-${String(greg.month).padStart(2, '0')}-${String(greg.day).padStart(2, '0')}`;
    onSelectDate(formatted, isoDate);
    onClose();
  };

  const handleSelectToday = () => {
    const today = EthiopianCalendarHelper.getCurrentEthiopianDate();
    setSelectedYear(today.year);
    setSelectedMonth(today.month);
    setSelectedDay(today.day);
    handleApply(today.day);
  };

  // Gregorian equivalent preview for currently selected date
  const currentGreg = EthiopianCalendarHelper.ethiopianToGregorian(
    selectedYear,
    selectedMonth,
    Math.min(selectedDay, daysInMonth)
  );

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/70 backdrop-blur-sm animate-in fade-in">
      <div className="w-full max-w-sm bg-white dark:bg-slate-900 rounded-3xl shadow-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
        {/* Header */}
        <div className="bg-gradient-to-r from-emerald-700 to-green-600 p-4 text-white">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <CalendarIcon className="w-5 h-5" />
              <span className="font-bold text-sm">የኢትዮጵያ ዘመን አቆጣጠር (Ethiopian Calendar)</span>
            </div>
            <button
              onClick={onClose}
              className="p-1 rounded-lg hover:bg-white/20 text-white transition-colors"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          <div className="mt-3 flex items-baseline justify-between">
            <div>
              <div className="text-2xl font-black tracking-tight">
                {selectedDay} {EthiopianCalendarHelper.getMonthName(selectedMonth, useAmharic)}{' '}
                {selectedYear}
              </div>
              <div className="text-xs text-emerald-100 mt-0.5">
                Gregorian: {currentGreg.year}-{String(currentGreg.month).padStart(2, '0')}-
                {String(currentGreg.day).padStart(2, '0')}
              </div>
            </div>

            <button
              type="button"
              onClick={() => setUseAmharic(!useAmharic)}
              className="px-2 py-1 rounded bg-white/20 hover:bg-white/30 text-xs font-semibold"
            >
              {useAmharic ? 'EN' : 'አማርኛ'}
            </button>
          </div>
        </div>

        {/* Year and Month Selectors */}
        <div className="p-4 space-y-3">
          {/* Year Navigator */}
          <div className="flex items-center justify-between bg-slate-100 dark:bg-slate-800 p-1.5 rounded-xl">
            <button
              onClick={() => setSelectedYear((y) => y - 1)}
              className="p-1.5 rounded-lg hover:bg-white dark:hover:bg-slate-700 text-slate-700 dark:text-slate-300"
            >
              <ChevronLeft className="w-4 h-4" />
            </button>
            <div className="text-center">
              <span className="font-bold text-sm text-slate-800 dark:text-slate-200">
                {selectedYear} E.C.
              </span>
              {isLeap && (
                <span className="ml-2 text-[10px] font-bold px-1.5 py-0.5 rounded bg-emerald-100 dark:bg-emerald-950 text-emerald-700 dark:text-emerald-300">
                  ዘመነ ሉቃስ (Leap)
                </span>
              )}
            </div>
            <button
              onClick={() => setSelectedYear((y) => y + 1)}
              className="p-1.5 rounded-lg hover:bg-white dark:hover:bg-slate-700 text-slate-700 dark:text-slate-300"
            >
              <ChevronRight className="w-4 h-4" />
            </button>
          </div>

          {/* Month Grid (13 Months including Pagume) */}
          <div className="grid grid-cols-4 gap-1.5 text-xs">
            {Array.from({ length: 13 }, (_, i) => i + 1).map((m) => {
              const isSelected = selectedMonth === m;
              const isPagume = m === 13;
              return (
                <button
                  key={m}
                  onClick={() => {
                    setSelectedMonth(m);
                    if (selectedDay > (isPagume ? (isLeap ? 6 : 5) : 30)) {
                      setSelectedDay(1);
                    }
                  }}
                  className={`py-1.5 px-1 rounded-lg font-medium transition-all ${
                    isSelected
                      ? 'bg-emerald-600 text-white font-bold shadow-sm'
                      : isPagume
                      ? 'bg-amber-100 dark:bg-amber-950/60 text-amber-800 dark:text-amber-300 hover:bg-amber-200'
                      : 'bg-slate-50 dark:bg-slate-800/80 text-slate-700 dark:text-slate-300 hover:bg-slate-200/60'
                  }`}
                >
                  {EthiopianCalendarHelper.getMonthName(m, useAmharic)}
                </button>
              );
            })}
          </div>

          {/* Days Grid */}
          <div className="pt-2 border-t border-slate-100 dark:border-slate-800">
            <div className="text-[11px] font-bold text-slate-400 dark:text-slate-500 mb-2">
              Select Day (1 - {daysInMonth})
            </div>
            <div className="grid grid-cols-7 gap-1 text-center">
              {Array.from({ length: daysInMonth }, (_, i) => i + 1).map((d) => {
                const isSelected = selectedDay === d;
                return (
                  <button
                    key={d}
                    onClick={() => {
                      setSelectedDay(d);
                      handleApply(d);
                    }}
                    className={`h-8 rounded-lg text-xs font-semibold transition-all ${
                      isSelected
                        ? 'bg-emerald-600 text-white shadow-md shadow-emerald-600/30'
                        : 'hover:bg-slate-100 dark:hover:bg-slate-800 text-slate-700 dark:text-slate-300'
                    }`}
                  >
                    {d}
                  </button>
                );
              })}
            </div>
          </div>
        </div>

        {/* Footer Actions */}
        <div className="p-3 bg-slate-50 dark:bg-slate-800/50 border-t border-slate-200 dark:border-slate-800 flex items-center justify-between">
          <button
            type="button"
            onClick={handleSelectToday}
            className="px-3 py-1.5 rounded-xl bg-slate-200 dark:bg-slate-700 hover:bg-slate-300 text-xs font-bold text-slate-700 dark:text-slate-200 transition-colors"
          >
            ዛሬ (Today)
          </button>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onClose}
              className="px-3 py-1.5 rounded-xl text-xs font-semibold text-slate-600 dark:text-slate-400 hover:bg-slate-200 dark:hover:bg-slate-700"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={() => handleApply()}
              className="px-4 py-1.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-sm transition-all"
            >
              Select
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
