/**
 * Custom Lightweight HTML5 Canvas Chart Renderer
 * Zero external library dependencies - 100% offline runnable.
 */

const HostelCharts = {
    // Renders a high-resolution Donut / Pie Chart
    renderDonutChart: function (canvasId, dataMap, colors) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        const width = canvas.width;
        const height = canvas.height;
        ctx.clearRect(0, 0, width, height);

        const keys = Object.keys(dataMap);
        const values = Object.values(dataMap);
        const total = values.reduce((a, b) => a + b, 0);

        if (total === 0) {
            ctx.fillStyle = '#94a3b8';
            ctx.font = '14px sans-serif';
            ctx.textAlign = 'center';
            ctx.fillText('No data available', width / 2, height / 2);
            return;
        }

        const defaultColors = [
            '#2563eb', '#059669', '#d97706', '#dc2626',
            '#7c3aed', '#0891b2', '#db2777', '#4b5563'
        ];
        const palette = colors || defaultColors;

        const centerX = width / 2;
        const centerY = height / 2;
        const radius = Math.min(centerX, centerY) - 20;
        const innerRadius = radius * 0.55;

        let startAngle = -0.5 * Math.PI;

        for (let i = 0; i < values.length; i++) {
            const sliceAngle = (values[i] / total) * 2 * Math.PI;
            const endAngle = startAngle + sliceAngle;

            ctx.beginPath();
            ctx.arc(centerX, centerY, radius, startAngle, endAngle);
            ctx.arc(centerX, centerY, innerRadius, endAngle, startAngle, true);
            ctx.closePath();
            ctx.fillStyle = palette[i % palette.length];
            ctx.fill();

            startAngle = endAngle;
        }

        // Inner text (Total)
        ctx.fillStyle = '#0f172a';
        ctx.font = 'bold 22px sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(total, centerX, centerY - 6);

        ctx.fillStyle = '#64748b';
        ctx.font = '11px sans-serif';
        ctx.fillText('TOTAL', centerX, centerY + 14);
    },

    // Renders a Bar Chart for Status distribution
    renderBarChart: function (canvasId, dataMap, colors) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;
        const ctx = canvas.getContext('2d');
        const width = canvas.width;
        const height = canvas.height;
        ctx.clearRect(0, 0, width, height);

        const keys = Object.keys(dataMap);
        const values = Object.values(dataMap);
        const maxVal = Math.max(...values, 5);

        const paddingLeft = 40;
        const paddingBottom = 40;
        const paddingTop = 20;
        const chartWidth = width - paddingLeft - 20;
        const chartHeight = height - paddingBottom - paddingTop;

        const barWidth = Math.min(36, (chartWidth / keys.length) * 0.6);
        const gap = chartWidth / keys.length;

        // Draw horizontal grid lines
        ctx.strokeStyle = '#f1f5f9';
        ctx.lineWidth = 1;
        for (let g = 0; g <= 4; g++) {
            const y = paddingTop + (chartHeight / 4) * g;
            ctx.beginPath();
            ctx.moveTo(paddingLeft, y);
            ctx.lineTo(width - 20, y);
            ctx.stroke();

            const labelVal = Math.round(maxVal - (maxVal / 4) * g);
            ctx.fillStyle = '#94a3b8';
            ctx.font = '10px sans-serif';
            ctx.textAlign = 'right';
            ctx.fillText(labelVal, paddingLeft - 8, y + 3);
        }

        const barColors = colors || ['#0284c7', '#d97706', '#4f46e5', '#ca8a04', '#059669', '#64748b'];

        for (let i = 0; i < keys.length; i++) {
            const val = values[i];
            const barH = (val / maxVal) * chartHeight;
            const x = paddingLeft + (i * gap) + (gap - barWidth) / 2;
            const y = height - paddingBottom - barH;

            // Bar fill
            ctx.fillStyle = barColors[i % barColors.length];
            ctx.beginPath();
            ctx.roundRect ? ctx.roundRect(x, y, barWidth, barH, [4, 4, 0, 0]) : ctx.rect(x, y, barWidth, barH);
            ctx.fill();

            // Value on top
            if (val > 0) {
                ctx.fillStyle = '#1e293b';
                ctx.font = 'bold 11px sans-serif';
                ctx.textAlign = 'center';
                ctx.fillText(val, x + barWidth / 2, y - 5);
            }

            // X label
            ctx.fillStyle = '#475569';
            ctx.font = '10px sans-serif';
            ctx.textAlign = 'center';
            const shortKey = keys[i].length > 8 ? keys[i].substring(0, 7) + '..' : keys[i];
            ctx.fillText(shortKey, x + barWidth / 2, height - paddingBottom + 16);
        }
    }
};
