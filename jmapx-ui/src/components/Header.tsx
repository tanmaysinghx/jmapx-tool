import React from 'react';
import { Network, Server, Layers, Cpu, LayoutGrid, RefreshCw } from 'lucide-react';
import { useGraphStore } from '../state/useGraphStore';

export const Header: React.FC = () => {
  const { graphData, layoutAlgorithm, setLayoutAlgorithm, fetchGraphData, isLoading } = useGraphStore();

  return (
    <header className="glass-panel" style={{ height: '64px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '0 1.5rem', zIndex: 20 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
        <div style={{ background: 'linear-gradient(135deg, #38bdf8, #818cf8)', padding: '0.5rem', borderRadius: '8px', display: 'flex' }}>
          <Network size={22} color="#0f172a" />
        </div>
        <div>
          <span style={{ fontSize: '1.25rem', fontWeight: 700, letterSpacing: '-0.025em', color: '#f8fafc' }}>
            JMap<span style={{ color: '#38bdf8' }}>X</span>
          </span>
          <span style={{ fontSize: '0.75rem', color: '#94a3b8', marginLeft: '0.5rem', background: '#1e293b', padding: '0.1rem 0.4rem', borderRadius: '4px' }}>
            v0.1.0 (Java 25)
          </span>
        </div>
      </div>

      {graphData && (
        <div style={{ display: 'flex', alignItems: 'center', gap: '1.5rem', fontSize: '0.875rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#cbd5e1' }}>
            <Server size={16} color="#38bdf8" />
            <span>Artifact: <strong style={{ color: '#f8fafc' }}>{graphData.metadata.applicationName}</strong></span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#cbd5e1' }}>
            <Layers size={16} color="#818cf8" />
            <span>Nodes: <strong style={{ color: '#38bdf8' }}>{graphData.metadata.summary.totalNodes}</strong></span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#cbd5e1' }}>
            <Cpu size={16} color="#34d399" />
            <span>Classes: <strong style={{ color: '#34d399' }}>{graphData.metadata.summary.totalClasses}</strong></span>
          </div>
        </div>
      )}

      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', background: '#1e293b', borderRadius: '6px', padding: '0.2rem 0.5rem', gap: '0.4rem' }}>
          <LayoutGrid size={14} color="#94a3b8" />
          <select
            value={layoutAlgorithm}
            onChange={(e) => setLayoutAlgorithm(e.target.value as any)}
            style={{ background: 'transparent', border: 'none', color: '#f8fafc', fontSize: '0.85rem', cursor: 'pointer', outline: 'none' }}
          >
            <option value="cose" style={{ background: '#1e293b' }}>Hierarchical (COSE)</option>
            <option value="breadthfirst" style={{ background: '#1e293b' }}>Tree (Breadthfirst)</option>
            <option value="concentric" style={{ background: '#1e293b' }}>Layered (Concentric)</option>
            <option value="circle" style={{ background: '#1e293b' }}>Circular</option>
          </select>
        </div>

        <button
          onClick={() => fetchGraphData()}
          disabled={isLoading}
          style={{
            background: '#1e293b',
            border: '1px solid #334155',
            color: '#f8fafc',
            padding: '0.4rem 0.8rem',
            borderRadius: '6px',
            cursor: 'pointer',
            display: 'flex',
            alignItems: 'center',
            gap: '0.4rem',
            fontSize: '0.85rem'
          }}
        >
          <RefreshCw size={14} className={isLoading ? 'spin' : ''} />
          Reload Graph
        </button>
      </div>
    </header>
  );
};
