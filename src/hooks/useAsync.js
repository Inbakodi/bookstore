import { useCallback, useEffect, useRef, useState } from 'react';

/**
 * Runs an async function on mount / when deps change and exposes { data, loading, error, reload }.
 * Stale responses are ignored.
 */
export function useAsync(fn, deps = []) {
  const [state, setState] = useState({ data: null, loading: true, error: null });
  const reqId = useRef(0);

  // eslint-disable-next-line react-hooks/exhaustive-deps
  const run = useCallback(fn, deps);

  const load = useCallback(() => {
    const id = ++reqId.current;
    setState((s) => ({ ...s, loading: true, error: null }));
    run()
      .then((data) => id === reqId.current && setState({ data, loading: false, error: null }))
      .catch((error) => id === reqId.current && setState({ data: null, loading: false, error }));
  }, [run]);

  useEffect(() => {
    load();
    return () => {
      reqId.current++;
    };
  }, [load]);

  return { ...state, reload: load };
}
