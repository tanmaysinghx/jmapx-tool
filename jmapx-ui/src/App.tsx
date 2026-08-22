import React, { useEffect } from 'react';
import { Header } from './components/Header';
import { FilterBar } from './components/FilterBar';
import { SearchBar } from './components/SearchBar';
import { GraphCanvas } from './components/GraphCanvas';
import { NodeInspector } from './components/NodeInspector';
import { useGraphStore } from './state/useGraphStore';
import { Loader2, AlertCircle } from 'lucide-react';

export const App: React.FC = () => {
  const { fetchGraphData, isLoading, error } = useGraphStore();

  useEffect(() => {
    fetchGraphData();
  }, [fetchGraphData]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', height: '100vh', width: '100vw', background: '#0b0f19' }}>
      <Header />

      <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '0.5rem 1.5rem', background: '#0f172a', borderBottom: '1px solid #1e293b' }}>
        <FilterBar />
        <SearchBar />
      </div>

      <div style={{ flex: 1, position: 'relative', overflow: 'hidden' }}>
        {isLoading && (
          <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', background: 'rgba(11, 15, 25, 0.85)', zIndex: 40 }}>
            <Loader2 size={36} color="#38bdf8" style={{ animation: 'spin 1s linear infinite' }} />
            <span style={{ color: '#94a3b8', marginTop: '1rem', fontSize: '0.9rem' }}>Loading application graph data...</span>
          </div>
        )}

        {error && (
          <div style={{ position: 'absolute', inset: 0, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', background: 'rgba(11, 15, 25, 0.95)', zIndex: 40 }}>
            <AlertCircle size={42} color="#f43f5e" />
            <span style={{ color: '#f43f5e', marginTop: '1rem', fontSize: '1rem', fontWeight: 600 }}>Failed to Load Application Map</span>
            <span style={{ color: '#94a3b8', marginTop: '0.5rem', fontSize: '0.85rem' }}>{error}</span>
          </div>
        )}

        <GraphCanvas />
        <NodeInspector />
      </div>
    </div>
  );
};

export default App;
