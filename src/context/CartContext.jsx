import { createContext, useCallback, useContext, useEffect, useMemo, useReducer } from 'react';
import { storage } from '../services/apiClient';
import { calcSubtotal } from '../utils/pricing';

const CART_KEY = 'bk_cart';
const CartContext = createContext(null);

const MAX_QTY = 20;

function reducer(state, action) {
  switch (action.type) {
    case 'ADD': {
      const { book, quantity } = action;
      const existing = state.find((i) => i.bookId === book.id);
      if (existing) {
        return state.map((i) =>
          i.bookId === book.id ? { ...i, quantity: Math.min(MAX_QTY, i.quantity + quantity) } : i,
        );
      }
      return [
        ...state,
        {
          bookId: book.id,
          title: book.title,
          author: book.author,
          price: book.price,
          cover: book.cover,
          quantity: Math.min(MAX_QTY, quantity),
        },
      ];
    }
    case 'SET_QTY':
      return state.map((i) =>
        i.bookId === action.bookId ? { ...i, quantity: Math.max(1, Math.min(MAX_QTY, action.quantity)) } : i,
      );
    case 'REMOVE':
      return state.filter((i) => i.bookId !== action.bookId);
    case 'CLEAR':
      return [];
    default:
      return state;
  }
}

export function CartProvider({ children }) {
  const [items, dispatch] = useReducer(reducer, [], () => storage.get(CART_KEY, []));

  useEffect(() => storage.set(CART_KEY, items), [items]);

  const addItem = useCallback((book, quantity = 1) => dispatch({ type: 'ADD', book, quantity }), []);
  const setQuantity = useCallback((bookId, quantity) => dispatch({ type: 'SET_QTY', bookId, quantity }), []);
  const removeItem = useCallback((bookId) => dispatch({ type: 'REMOVE', bookId }), []);
  const clearCart = useCallback(() => dispatch({ type: 'CLEAR' }), []);

  const value = useMemo(
    () => ({
      items,
      itemCount: items.reduce((n, i) => n + i.quantity, 0),
      subtotal: calcSubtotal(items),
      maxQuantity: MAX_QTY,
      addItem,
      setQuantity,
      removeItem,
      clearCart,
    }),
    [items, addItem, setQuantity, removeItem, clearCart],
  );
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export const useCart = () => {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used within CartProvider');
  return ctx;
};
