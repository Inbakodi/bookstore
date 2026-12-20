import { FREE_SHIPPING_THRESHOLD, POINT_VALUE, SHIPPING_FLAT } from './constants';

const round2 = (n) => Math.round(n * 100) / 100;

export const calcSubtotal = (items) =>
  round2(items.reduce((sum, i) => sum + i.price * i.quantity, 0));

export const calcShipping = (subtotal) =>
  subtotal === 0 || subtotal >= FREE_SHIPPING_THRESHOLD ? 0 : SHIPPING_FLAT;

/** Largest number of points that can be applied to an order (never exceeds balance or order value). */
export const maxRedeemablePoints = (balance, payableBeforePoints) =>
  Math.max(0, Math.min(balance, Math.floor(payableBeforePoints / POINT_VALUE)));

export function calcTotals(items, pointsToRedeem = 0) {
  const subtotal = calcSubtotal(items);
  const shipping = calcShipping(subtotal);
  const beforePoints = round2(subtotal + shipping);
  const pointsDiscount = round2(Math.min(pointsToRedeem * POINT_VALUE, beforePoints));
  return {
    subtotal,
    shipping,
    pointsDiscount,
    total: round2(beforePoints - pointsDiscount),
  };
}
