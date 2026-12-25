const files = import.meta.glob<string>('../assets/beads/*.webp', { eager: true, query: '?url', import: 'default' });
/** Five beads in a row, on a clear ground. */
export const beadUrl = (name: string) => files[`../assets/beads/${name}.webp`];
