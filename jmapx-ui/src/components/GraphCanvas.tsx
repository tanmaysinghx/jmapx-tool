import React, { useEffect, useRef } from 'react';
import cytoscape, { type Core } from 'cytoscape';
import { useGraphStore } from '../state/useGraphStore';

export const GraphCanvas: React.FC = () => {
  const containerRef = useRef<HTMLDivElement>(null);
  const cyRef = useRef<Core | null>(null);

  const { graphData, activeNodeTypes, activeEdgeTypes, layoutAlgorithm, setSelectedNode, selectedNode } = useGraphStore();

  useEffect(() => {
    if (!containerRef.current || !graphData) return;

    // Filter nodes & edges according to active types
    const filteredNodes = graphData.nodes.filter(n => activeNodeTypes.has(n.type));
    const validNodeIds = new Set(filteredNodes.map(n => n.id));
    const filteredEdges = graphData.edges.filter(
      e => activeEdgeTypes.has(e.type) && validNodeIds.has(e.source) && validNodeIds.has(e.target)
    );

    const elements: cytoscape.ElementDefinition[] = [
      ...filteredNodes.map(n => ({
        data: {
          id: n.id,
          label: n.label,
          type: n.type,
          parent: n.parent && validNodeIds.has(n.parent) ? n.parent : undefined,
        },
      })),
      ...filteredEdges.map(e => ({
        data: {
          id: e.id,
          source: e.source,
          target: e.target,
          type: e.type,
          confidence: e.confidence,
        },
      })),
    ];

    if (cyRef.current) {
      cyRef.current.destroy();
    }

    const cy = cytoscape({
      container: containerRef.current,
      elements,
      style: [
        {
          selector: 'node',
          style: {
            'label': 'data(label)',
            'color': '#f8fafc',
            'font-size': '11px',
            'font-family': 'Inter, system-ui, sans-serif',
            'text-valign': 'bottom',
            'text-margin-y': 5,
            'background-color': '#38bdf8',
            'border-width': 2,
            'border-color': '#0284c7',
            'width': 28,
            'height': 28,
          },
        },
        {
          selector: 'node[type = "PACKAGE"]',
          style: {
            'background-color': '#818cf8',
            'border-color': '#4f46e5',
            'shape': 'round-rectangle',
            'width': 36,
            'height': 36,
          },
        },
        {
          selector: 'node[type = "METHOD"]',
          style: {
            'background-color': '#34d399',
            'border-color': '#059669',
            'width': 20,
            'height': 20,
            'font-size': '9px',
          },
        },
        {
          selector: 'node[type = "MODULE"]',
          style: {
            'background-color': '#f59e0b',
            'border-color': '#d97706',
            'shape': 'hexagon',
            'width': 44,
            'height': 44,
          },
        },
        {
          selector: ':selected',
          style: {
            'border-width': 4,
            'border-color': '#f43f5e',
            'background-color': '#fb7185',
          },
        },
        {
          selector: 'edge',
          style: {
            'width': 1.5,
            'line-color': '#334155',
            'target-arrow-color': '#334155',
            'target-arrow-shape': 'triangle',
            'curve-style': 'bezier',
            'opacity': 0.7,
          },
        },
        {
          selector: 'edge[type = "CALLS"]',
          style: {
            'line-color': '#34d399',
            'target-arrow-color': '#34d399',
            'line-style': 'dashed',
          },
        },
        {
          selector: 'edge[type = "EXTENDS"]',
          style: {
            'line-color': '#818cf8',
            'target-arrow-color': '#818cf8',
            'target-arrow-shape': 'triangle-cross',
          },
        },
      ],
      layout: {
        name: layoutAlgorithm,
        animate: true,
        animationDuration: 500,
      } as any,
    });

    cy.on('tap', 'node', (evt) => {
      const nodeData = evt.target.data();
      const nodeObj = graphData.nodes.find(n => n.id === nodeData.id);
      if (nodeObj) {
        setSelectedNode(nodeObj);
      }
    });

    cy.on('tap', (evt) => {
      if (evt.target === cy) {
        setSelectedNode(null);
      }
    });

    cyRef.current = cy;

    return () => {
      cy.destroy();
    };
  }, [graphData, activeNodeTypes, activeEdgeTypes, layoutAlgorithm]);

  // Center/focus on selected node
  useEffect(() => {
    if (cyRef.current && selectedNode) {
      const ele = cyRef.current.getElementById(selectedNode.id);
      if (ele.length > 0) {
        cyRef.current.animate({
          center: { eles: ele },
          zoom: 1.5,
        }, { duration: 400 });
      }
    }
  }, [selectedNode]);

  return (
    <div
      ref={containerRef}
      style={{
        flex: 1,
        width: '100%',
        height: '100%',
        background: '#0b0f19',
        position: 'relative',
      }}
    />
  );
};
