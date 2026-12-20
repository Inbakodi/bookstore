export const SHIPPING_FLAT = 4.99;
export const FREE_SHIPPING_THRESHOLD = 35;
/** 1 gift point = $0.01 (100 points = $1). */
export const POINT_VALUE = 0.01;
/** Orders can only be cancelled within this many hours of being placed. */
export const CANCEL_WINDOW_HOURS = 48;

export const ORDER_STATUS = {
  PROCESSING: 'Processing',
  SHIPPED: 'Shipped',
  DELIVERED: 'Delivered',
  CANCELLED: 'Cancelled',
};
