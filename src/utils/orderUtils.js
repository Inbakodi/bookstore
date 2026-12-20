import { CANCEL_WINDOW_HOURS, ORDER_STATUS } from './constants';

export const cancelDeadline = (order) =>
  new Date(new Date(order.placedAt).getTime() + CANCEL_WINDOW_HOURS * 3600 * 1000);

/**
 * Cancellation rules:
 *  - order must still be "Processing" (not shipped / delivered / already cancelled)
 *  - order must have been placed within the last 48 hours
 */
export function getCancellationEligibility(order) {
  if (order.status === ORDER_STATUS.CANCELLED) {
    return { eligible: false, reason: 'This order has already been cancelled.' };
  }
  if (order.status !== ORDER_STATUS.PROCESSING) {
    return { eligible: false, reason: `Orders that are ${order.status.toLowerCase()} cannot be cancelled.` };
  }
  if (Date.now() > cancelDeadline(order).getTime()) {
    return { eligible: false, reason: `The ${CANCEL_WINDOW_HOURS}-hour cancellation window has passed.` };
  }
  return { eligible: true, reason: '' };
}
