import React from 'react';
import { Search, X } from 'lucide-react';
import { useGraphStore } from '../state/useGraphStore';

export const SearchBar: React.FC = () => {
  const { searchQuery, setSearchQuery, graphData, setSelectedNode } = useGraphStore();

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = e.target.value;
    setSearchQuery(val);

    if (val.trim().length > 1 && graphData) {
      const match = graphData.nodes.find(n => n.label.toLowerCase().includes(val.toLowerCase()));
      if (match) {
        setSelectedNode(match);
      }
    }
  };

  return (
    <div style={{ position: 'relative', width: '320px' }}>
      <Search size={16} color="#64748b" style={{ position: 'absolute', left: '10px', top: '50%', transform: 'translateY(-50%)' }} />
      <input
        type="text"
        placeholder="Search classes, methods, packages..."
        value={searchQuery}
        onChange={handleSearchChange}
        style={{
          width: '100%',
          background: '#0f172a',
          border: '1px solid #334155',
          borderRadius: '8px',
          padding: '0.45rem 2rem 0.45rem 2.2rem',
          color: '#f8fafc',
          fontSize: '0.85rem',
          outline: 'none',
          boxSizing: 'border-box'
        }}
      />
      {searchQuery && (
        <button
          onClick={() => setSearchQuery('')}
          style={{ position: 'absolute', right: '8px', top: '50%', transform: 'translateY(-50%)', background: 'none', border: 'none', color: '#64748b', cursor: 'pointer' }}
        >
          <X size={14} />
        </button>
      )}
    </div>
  );
};
