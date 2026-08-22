import React from 'react';
import { Filter } from 'lucide-react';
import { useGraphStore } from '../state/useGraphStore';
import type { NodeType, EdgeType } from '../types/graph';

export const FilterBar: React.FC = () => {
  const { activeNodeTypes, toggleNodeType, activeEdgeTypes, toggleEdgeType } = useGraphStore();

  const nodeTypes: { type: NodeType; label: string; color: string }[] = [
    { type: 'PACKAGE', label: 'Packages', color: '#818cf8' },
    { type: 'CLASS', label: 'Classes', color: '#38bdf8' },
    { type: 'METHOD', label: 'Methods', color: '#34d399' },
    { type: 'MODULE', label: 'Modules/JARs', color: '#f59e0b' },
  ];

  const edgeTypes: { type: EdgeType; label: string }[] = [
    { type: 'CONTAINS', label: 'Hierarchy (CONTAINS)' },
    { type: 'CALLS', label: 'Invocations (CALLS)' },
    { type: 'EXTENDS', label: 'Inheritance (EXTENDS)' },
    { type: 'IMPLEMENTS', label: 'Interfaces (IMPLEMENTS)' },
  ];

  return (
    <div className="glass-panel" style={{ padding: '0.75rem 1.5rem', display: 'flex', alignItems: 'center', gap: '2rem', fontSize: '0.85rem', zIndex: 10 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#94a3b8', fontWeight: 600 }}>
        <Filter size={16} />
        <span>Filters:</span>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
        <span style={{ color: '#64748b', fontSize: '0.75rem', fontWeight: 600, textTransform: 'uppercase' }}>Nodes:</span>
        {nodeTypes.map(({ type, label, color }) => {
          const active = activeNodeTypes.has(type);
          return (
            <button
              key={type}
              onClick={() => toggleNodeType(type)}
              style={{
                background: active ? `${color}22` : '#1e293b',
                border: `1px solid ${active ? color : '#334155'}`,
                color: active ? color : '#64748b',
                padding: '0.25rem 0.6rem',
                borderRadius: '16px',
                cursor: 'pointer',
                fontSize: '0.75rem',
                fontWeight: 500,
                transition: 'all 0.2s ease'
              }}
            >
              {label}
            </button>
          );
        })}
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
        <span style={{ color: '#64748b', fontSize: '0.75rem', fontWeight: 600, textTransform: 'uppercase' }}>Edges:</span>
        {edgeTypes.map(({ type, label }) => {
          const active = activeEdgeTypes.has(type);
          return (
            <button
              key={type}
              onClick={() => toggleEdgeType(type)}
              style={{
                background: active ? 'rgba(56, 189, 248, 0.15)' : '#1e293b',
                border: `1px solid ${active ? '#38bdf8' : '#334155'}`,
                color: active ? '#38bdf8' : '#64748b',
                padding: '0.25rem 0.6rem',
                borderRadius: '16px',
                cursor: 'pointer',
                fontSize: '0.75rem',
                fontWeight: 500,
                transition: 'all 0.2s ease'
              }}
            >
              {label}
            </button>
          );
        })}
      </div>
    </div>
  );
};
