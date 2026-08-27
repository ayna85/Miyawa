import React, { useState } from 'react';
import { Sparkles, Check, ChevronRight, ChevronLeft, X, ShieldCheck, Calendar, Database } from 'lucide-react';

interface WalkthroughModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const WalkthroughModal: React.FC<WalkthroughModalProps> = ({ isOpen, onClose }) => {
  const [currentSlide, setCurrentSlide] = useState(0);

  if (!isOpen) return null;

  const slides = [
    {
      title: "MA'ED Pure Iodized Table Salt (ማዕድ ጨው)",
      subtitle: 'Nutritional Standard & Factory Quality Packaging',
      description:
        'MA\'ED Salt delivers pure iodized crystal table salt, refined to national health and safety specifications. Track 1kg, 500g, and 25kg commercial batches seamlessly.',
      badge: 'MA\'ED PRODUCT',
      color: 'from-emerald-600 to-green-600',
      icon: <Sparkles className="w-10 h-10 text-white" />,
    },
    {
      title: 'Miyawa 3A Salt Operator · Hiriya Abdii',
      subtitle: 'Precision Batch Logging & Workflow Operations',
      description:
        'Designed specifically for operator workflows. Record daily production runs, unit prices in ETB, quality inspection statuses, and operator sign-offs in real time.',
      badge: 'OPERATOR STATION 3A',
      color: 'from-teal-600 to-emerald-700',
      icon: <Calendar className="w-10 h-10 text-white" />,
    },
    {
      title: 'Real-time Records & Cloud Protection',
      subtitle: 'Ethiopian Calendar, Smart Formulas & Offline Sync',
      description:
        'Enjoy dual Ethiopian (13-month) and Gregorian date support, dynamic formula calculations (SUM, AVG, MIN, MAX, IF), IndexedDB offline caching, and automatic Firestore synchronization across all your devices.',
      badge: 'DATA PROTECTION & SYNC',
      color: 'from-sky-600 to-emerald-600',
      icon: <Database className="w-10 h-10 text-white" />,
    },
  ];

  const slide = slides[currentSlide];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-950/80 backdrop-blur-md animate-in fade-in">
      <div className="w-full max-w-md bg-white dark:bg-slate-900 rounded-3xl shadow-2xl border border-slate-200 dark:border-slate-800 overflow-hidden">
        {/* Visual Hero Header */}
        <div className={`p-8 bg-gradient-to-br ${slide.color} text-white text-center relative`}>
          <button
            onClick={onClose}
            className="absolute top-4 right-4 p-1.5 rounded-full bg-black/20 hover:bg-black/40 text-white transition-colors"
          >
            <X className="w-4 h-4" />
          </button>

          <div className="w-20 h-20 mx-auto rounded-3xl bg-white/10 backdrop-blur-sm border border-white/20 flex items-center justify-center shadow-2xl mb-4 animate-in zoom-in">
            {slide.icon}
          </div>

          <span className="text-[10px] font-black uppercase tracking-widest px-2.5 py-1 rounded-full bg-white/20 border border-white/30 inline-block mb-2">
            {slide.badge}
          </span>
          <h2 className="text-xl font-black leading-tight tracking-tight">
            {slide.title}
          </h2>
          <p className="text-xs text-white/80 mt-1 font-medium">
            {slide.subtitle}
          </p>
        </div>

        {/* Content Body */}
        <div className="p-6">
          <p className="text-xs text-slate-600 dark:text-slate-300 leading-relaxed text-center min-h-[60px]">
            {slide.description}
          </p>

          {/* Dots Indicator */}
          <div className="flex justify-center gap-1.5 my-6">
            {slides.map((_, i) => (
              <div
                key={i}
                className={`h-2 rounded-full transition-all ${
                  currentSlide === i ? 'w-6 bg-emerald-600' : 'w-2 bg-slate-200 dark:bg-slate-700'
                }`}
              />
            ))}
          </div>

          {/* Navigation Controls */}
          <div className="flex items-center justify-between gap-3">
            {currentSlide > 0 ? (
              <button
                type="button"
                onClick={() => setCurrentSlide((s) => s - 1)}
                className="flex items-center gap-1 px-4 py-2.5 rounded-xl border border-slate-200 dark:border-slate-700 text-xs font-bold text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
              >
                <ChevronLeft className="w-4 h-4" />
                <span>Back</span>
              </button>
            ) : (
              <div />
            )}

            {currentSlide < slides.length - 1 ? (
              <button
                type="button"
                onClick={() => setCurrentSlide((s) => s + 1)}
                className="flex items-center gap-1 px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-md shadow-emerald-600/20 active:scale-95 transition-all"
              >
                <span>Next Slide</span>
                <ChevronRight className="w-4 h-4" />
              </button>
            ) : (
              <button
                type="button"
                onClick={onClose}
                className="flex items-center gap-1 px-6 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold shadow-md shadow-emerald-600/20 active:scale-95 transition-all"
              >
                <Check className="w-4 h-4" />
                <span>Get Started</span>
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
