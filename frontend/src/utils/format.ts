export const money = (n: number) => '₹' + n.toLocaleString('en-IN')

export const signedMoney = (n: number, direction: 'IN' | 'OUT') =>
    (direction === 'IN' ? '+' : '−') + money(n)

export const dateTime = (iso: string) =>
    new Date(iso).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' })

export const initials = (name: string) =>
    name.split(' ').map(part => part[0]).slice(0, 2).join('').toUpperCase()