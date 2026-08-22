import React from 'react';
import { X, Box, Code, GitCommit, CornerDownRight } from 'lucide-react';
import { useGraphStore } from '../state/useGraphStore';

export const NodeInspector: React.FC = () => {
  const { selectedNode, setSelectedNode, graphData } = useGraphStore();

  if (!selectedNode) return null;

  const connectedEdges = graphData?.edges.filter(
    e => e.source === selectedNode.id || e.target === selectedNode.id
  ) || [];

  const callers = connectedEdges.filter(e => e.target === selectedNode.id && e.type === 'CALLS');
  const callees = connectedEdges.filter(e => e.source === selectedNode.id && e.type === 'CALLS');

  return (
    <div
      className="glass-panel"
      style={{
        position: 'absolute',
        right: '1.5rem',
        top: '7rem',
        bottom: '1.5rem',
        width: '380px',
        borderRadius: '12px',
        display: 'flex',
        flexDirection: 'column',
        zIndex: 30,
        overflow: 'hidden'
      }}
    >
      {/* Header */}
      <div style={{ padding: '1rem 1.25rem', borderBottom: '1px solid #334155', display: 'flex', alignItems: 'center', justifyContent: 'space-between', background: 'rgba(30, 41, 59, 0.5)' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <Box size={18} color="#38bdf8" />
          <span style={{ fontWeight: 600, fontSize: '0.95rem', color: '#f8fafc' }}>Node Inspector</span>
        </div>
        <button
          onClick={() => setSelectedNode(null)}
          style={{ background: 'none', border: 'none', color: '#94a3b8', cursor: 'pointer', padding: '0.2rem' }}
        >
          <X size={18} />
        </button>
      </div>

      {/* Body */}
      <div style={{ padding: '1.25rem', overflowY: 'auto', flex: 1, display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
        <div>
          <div style={{ fontSize: '0.75rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 600, marginBottom: '0.25rem' }}>
            {selectedNode.type}
          </div>
          <div style={{ fontSize: '1.1rem', fontWeight: 700, color: '#38bdf8', wordBreak: 'break-all' }}>
            {selectedNode.label}
          </div>
          {selectedNode.package && (
            <div style={{ fontSize: '0.8rem', color: '#94a3b8', marginTop: '0.25rem' }}>
              Package: <code>{selectedNode.package}</code>
            </div>
          )}
        </div>

        {/* Attributes Card */}
        {selectedNode.attributes && Object.keys(selectedNode.attributes).length > 0 && (
          <div className="glass-card" style={{ padding: '0.85rem', borderRadius: '8px' }}>
            <div style={{ fontSize: '0.75rem', color: '#94a3b8', fontWeight: 600, marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Code size={14} color="#818cf8" />
              <span>Attributes & Modifiers</span>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem', fontSize: '0.8rem' }}>
              {Object.entries(selectedNode.attributes).map(([key, val]) => (
                <div key={key} style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <span style={{ color: '#64748b' }}>{key}:</span>
                  <span style={{ color: '#f8fafc', fontWeight: 500 }}>{Array.isArray(val) ? val.join(', ') || 'None' : String(val)}</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Callers List */}
        {callers.length > 0 && (
          <div className="glass-card" style={{ padding: '0.85rem', borderRadius: '8px' }}>
            <div style={{ fontSize: '0.75rem', color: '#94a3b8', fontWeight: 600, marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <GitCommit size={14} color="#34d399" />
              <span>Callers ({callers.length})</span>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem', fontSize: '0.75rem' }}>
              {callers.map(edge => (
                <div key={edge.id} style={{ background: '#0f172a', padding: '0.4rem 0.6rem', borderRadius: '4px', wordBreak: 'break-all', color: '#a5f3fc' }}>
                  {edge.source.replace('method:', '')}
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Callees List */}
        {callees.length > 0 && (
          <div className="glass-card" style={{ padding: '0.85rem', borderRadius: '8px' }}>
            <div style={{ fontSize: '0.75rem', color: '#94a3b8', fontWeight: 600, marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <CornerDownRight size={14} color="#f43f5e" />
              <span>Callees ({callees.length})</span>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem', fontSize: '0.75rem' }}>
              {callees.map(edge => (
                <div key={edge.id} style={{ background: '#0f172a', padding: '0.4rem 0.6rem', borderRadius: '4px', wordBreak: 'break-all', color: '#fca5a5' }}>
                  {edge.target.replace('method:', '')}
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
