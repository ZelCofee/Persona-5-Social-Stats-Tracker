/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{js,ts,html,css}'
  ],
  theme: {
    extend: {
      colors: {
        'p5-black': '#0D0D0D',
        'p5-red': '#D91616',
        'p5-yellow': '#FFC800'
      },
      fontFamily: {
        anton: ['Anton', 'Impact', 'sans-serif'],
        barlow: ['"Barlow Condensed"', 'sans-serif'],
        inter: ['Inter', 'sans-serif']
      }
    }
  },
  safelist: [
    'p5-lock',
    'has-wp',
    'quick',
    'badge-pop',
    'rank-up-banner',
    'floating-note',
    'p5-badge-yellow',
    'p5-card',
    'p5-btn-red',
    'p5-btn-white',
    { pattern: /^p5w-/ },
    { pattern: /^agw-/ },
    { pattern: /^agg\d$/ },
    { pattern: /^pgt-/ },
    { pattern: /^bg-/ },
    { pattern: /^border-/ },
    { pattern: /^text-/ }
  ],
  plugins: []
};
