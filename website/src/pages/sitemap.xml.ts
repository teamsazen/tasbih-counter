import type { APIRoute } from 'astro';
import { dhikrs } from '../data/dhikr.ts';

export const GET: APIRoute = ({ site }) => {
  const pages = ['/', ...dhikrs.map(({ id }) => `/${id}`), '/privacy', '/terms'];
  const urls = pages.map(path => `  <url><loc>${new URL(path, site)}</loc></url>`).join('\n');
  return new Response(`<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls}\n</urlset>\n`, { headers: { 'Content-Type': 'application/xml' } });
};
