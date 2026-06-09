import { PageContainer } from '@ant-design/pro-components';
import { useModel } from '@umijs/max';
import { Card, Typography, Row, Col, Spin, Empty, Statistic } from 'antd';
import { Line, Pie } from '@ant-design/charts';
import React, { useEffect, useRef, useState } from 'react';
import { statistic as getStatistics } from '@/services/test-swagger/loginController';
import dayjs from 'dayjs';

const { Title, Paragraph } = Typography;

// 粒子背景组件
const ParticleBackground: React.FC = () => {
  const canvasRef = useRef<HTMLCanvasElement>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let animationId: number;
    let particles: Array<{
      x: number;
      y: number;
      vx: number;
      vy: number;
      radius: number;
      color: string;
    }> = [];

    const resize = () => {
      canvas.width = window.innerWidth;
      canvas.height = window.innerHeight;
    };
    resize();
    window.addEventListener('resize', resize);

    // 创建粒子
    const particleCount = 80;
    const colors = ['#00d4ff', '#a855f7', '#6366f1', '#06b6d4'];
    for (let i = 0; i < particleCount; i++) {
      particles.push({
        x: Math.random() * canvas.width,
        y: Math.random() * canvas.height,
        vx: (Math.random() - 0.5) * 0.5,
        vy: (Math.random() - 0.5) * 0.5,
        radius: Math.random() * 2 + 1,
        color: colors[Math.floor(Math.random() * colors.length)],
      });
    }

    const animate = () => {
      ctx.fillStyle = 'rgba(11, 15, 39, 0.15)';
      ctx.fillRect(0, 0, canvas.width, canvas.height);

      // 更新和绘制粒子
      particles.forEach((p, i) => {
        p.x += p.vx;
        p.y += p.vy;

        // 边界反弹
        if (p.x < 0 || p.x > canvas.width) p.vx *= -1;
        if (p.y < 0 || p.y > canvas.height) p.vy *= -1;

        // 绘制粒子
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2);
        ctx.fillStyle = p.color;
        ctx.shadowBlur = 10;
        ctx.shadowColor = p.color;
        ctx.fill();
        ctx.shadowBlur = 0;

        // 绘制连线
        for (let j = i + 1; j < particles.length; j++) {
          const dx = particles[j].x - p.x;
          const dy = particles[j].y - p.y;
          const distance = Math.sqrt(dx * dx + dy * dy);

          if (distance < 150) {
            ctx.beginPath();
            ctx.moveTo(p.x, p.y);
            ctx.lineTo(particles[j].x, particles[j].y);
            ctx.strokeStyle = `rgba(100, 180, 255, ${0.15 * (1 - distance / 150)})`;
            ctx.lineWidth = 0.5;
            ctx.stroke();
          }
        }
      });

      animationId = requestAnimationFrame(animate);
    };

    animate();

    return () => {
      cancelAnimationFrame(animationId);
      window.removeEventListener('resize', resize);
    };
  }, []);

  return (
    <canvas
      ref={canvasRef}
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        width: '100%',
        height: '100%',
        zIndex: 0,
        background: 'linear-gradient(135deg, #0a0e27 0%, #1a1040 50%, #0d1b3e 100%)',
      }}
    />
  );
};

// 毛玻璃卡片样式
const glassCardStyle: React.CSSProperties = {
  borderRadius: 16,
  border: '1px solid rgba(100, 180, 255, 0.12)',
  background: 'rgba(16, 24, 64, 0.5)',
  backdropFilter: 'blur(20px)',
  WebkitBackdropFilter: 'blur(20px)',
  boxShadow: '0 8px 32px rgba(0, 100, 255, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.05)',
};

const Welcome: React.FC = () => {
  const { initialState } = useModel('@@initialState');
  const currentUser = initialState?.currentUser;
  const [data, setData] = useState<API.StatisticsDaily[]>([]);
  const [loading, setLoading] = useState(false);

  // 获取统计数据
  const fetchData = async () => {
    setLoading(true);
    try {
      const res = await getStatistics({
        statisticsDaily: {
          beginTime: dayjs().subtract(6, 'days').format('YYYY-MM-DD'),
          endTime: dayjs().format('YYYY-MM-DD'),
        },
        pageQuery: {
          pageSize: 999,
          pageNum: 1,
        },
      });
      if (res.code === 200) {
        // 按日期升序排列
        const sorted = (res.rows || []).sort(
          (a, b) => dayjs(a.createTime).valueOf() - dayjs(b.createTime).valueOf(),
        );
        setData(sorted);
      }
    } catch (error) {
      console.error('获取统计数据失败', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  // 最新一天的数据
  const latest = data[data.length - 1] || {};

  // 趋势图数据
  const trendData = data.flatMap((item) => [
    {
      date: dayjs(item.createTime).format('MM-DD'),
      value: item.totalOrders || 0,
      type: '订单量',
    },
    {
      date: dayjs(item.createTime).format('MM-DD'),
      value: Number(item.totalPayment) || 0,
      type: '收款金额',
    },
  ]);

  // 订单类型分布数据（取最新一天）
  const pieData = [
    { type: '帮取送', value: latest.deliveryOrders || 0, color: '#00d4ff' },
    { type: '代买', value: latest.purchaseOrders || 0, color: '#a855f7' },
    { type: '万能帮', value: latest.universalOrders || 0, color: '#6366f1' },
  ].filter((d) => d.value > 0);

  // 趋势图配置
  const lineConfig = {
    data: trendData,
    xField: 'date',
    yField: 'value',
    seriesField: 'type',
    smooth: true,
    height: 280,
    legend: {
      position: 'top-right',
      itemName: {
        style: { fill: 'rgba(200, 220, 255, 0.7)' },
      },
    },
    xAxis: {
      label: { style: { fill: 'rgba(200, 220, 255, 0.5)' } },
      line: { style: { stroke: 'rgba(100, 180, 255, 0.15)' } },
    },
    yAxis: {
      label: { style: { fill: 'rgba(200, 220, 255, 0.5)' } },
      grid: { line: { style: { stroke: 'rgba(100, 180, 255, 0.08)' } } },
    },
    tooltip: {
      domStyles: {
        'g2-tooltip': {
          background: 'rgba(16, 24, 64, 0.9)',
          border: '1px solid rgba(100, 180, 255, 0.2)',
          borderRadius: '8px',
          color: 'rgba(200, 220, 255, 0.9)',
        },
      },
    },
    animation: { appear: { animation: 'path-in', duration: 1000 } },
    theme: 'dark',
    color: ['#00d4ff', '#a855f7'],
  };

  // 饼图配置
  const pieConfig = {
    data: pieData.length > 0 ? pieData : [{ type: '暂无数据', value: 1, color: 'rgba(100, 180, 255, 0.2)' }],
    angleField: 'value',
    colorField: 'type',
    radius: 0.8,
    innerRadius: 0.6,
    height: 280,
    label: {
      type: 'inner',
      offset: '-30%',
      content: '{percentage}',
      style: {
        fill: '#fff',
        fontSize: 12,
      },
    },
    legend: {
      position: 'bottom',
      itemName: {
        style: { fill: 'rgba(200, 220, 255, 0.7)' },
      },
    },
    tooltip: {
      domStyles: {
        'g2-tooltip': {
          background: 'rgba(16, 24, 64, 0.9)',
          border: '1px solid rgba(100, 180, 255, 0.2)',
          borderRadius: '8px',
          color: 'rgba(200, 220, 255, 0.9)',
        },
      },
    },
    color: pieData.length > 0 ? ['#00d4ff', '#a855f7', '#6366f1'] : ['rgba(100, 180, 255, 0.2)'],
  };

  // 统计卡片配置
  const statCards = [
    {
      title: '今日订单数',
      value: latest.totalOrders || 0,
      suffix: '',
      color: '#00d4ff',
    },
    {
      title: '今日收款金额',
      value: Number(latest.totalPayment) || 0,
      prefix: '¥',
      precision: 2,
      color: '#a855f7',
    },
    {
      title: '今日新增用户',
      value: latest.newUsers || 0,
      suffix: '',
      color: '#6366f1',
    },
    {
      title: '完单率',
      value: Number(latest.completionRate) || 0,
      suffix: '%',
      precision: 2,
      color: '#06b6d4',
    },
  ];

  return (
    <PageContainer
      style={{
        background: 'transparent',
        position: 'relative',
        zIndex: 1,
      }}
    >
      <ParticleBackground />
      <div
        style={{
          position: 'relative',
          zIndex: 2,
        }}
      >
        {/* 数据看板区域 */}
        {loading ? (
          <div style={{ textAlign: 'center', padding: '40px' }}>
            <Spin size="large" tip="加载数据中..." />
          </div>
        ) : data.length === 0 ? (
          <Card style={{ ...glassCardStyle, marginBottom: 24 }} bodyStyle={{ padding: '40px' }}>
            <Empty
              description="暂无统计数据"
              image={Empty.PRESENTED_IMAGE_SIMPLE}
              style={{ color: 'rgba(200, 220, 255, 0.6)' }}
            />
          </Card>
        ) : (
          <>
            {/* 统计卡片 */}
            <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
              {statCards.map((card) => (
                <Col key={card.title} xs={24} sm={12} md={6}>
                  <Card
                    style={{
                      ...glassCardStyle,
                      borderTop: `2px solid ${card.color}40`,
                    }}
                    bodyStyle={{ padding: '20px 24px' }}
                  >
                    <div
                      style={{
                        fontSize: '13px',
                        color: 'rgba(180, 200, 240, 0.6)',
                        marginBottom: 8,
                      }}
                    >
                      {card.title}
                    </div>
                    <div
                      style={{
                        fontSize: '28px',
                        fontWeight: 700,
                        background: `linear-gradient(135deg, ${card.color} 0%, ${card.color}88 100%)`,
                        WebkitBackgroundClip: 'text',
                        WebkitTextFillColor: 'transparent',
                        backgroundClip: 'text',
                      }}
                    >
                      {card.prefix}
                      {card.precision !== undefined
                        ? Number(card.value).toFixed(card.precision)
                        : card.value}
                      {card.suffix}
                    </div>
                  </Card>
                </Col>
              ))}
            </Row>

            {/* 图表区域 */}
            <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
              <Col xs={24} lg={14}>
                <Card
                  style={glassCardStyle}
                  bodyStyle={{ padding: '16px 20px' }}
                  title={
                    <span style={{ color: 'rgba(200, 220, 255, 0.85)', fontSize: 16 }}>
                      近7天趋势
                    </span>
                  }
                >
                  <Line {...lineConfig} />
                </Card>
              </Col>
              <Col xs={24} lg={10}>
                <Card
                  style={glassCardStyle}
                  bodyStyle={{ padding: '16px 20px' }}
                  title={
                    <span style={{ color: 'rgba(200, 220, 255, 0.85)', fontSize: 16 }}>
                      今日订单类型分布
                    </span>
                  }
                >
                  <Pie {...pieConfig} />
                </Card>
              </Col>
            </Row>
          </>
        )}

        {/* 欢迎卡片 */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            minHeight: '40vh',
          }}
        >
          <Card
            style={{
              borderRadius: 24,
              maxWidth: '800px',
              width: '100%',
              border: '1px solid rgba(100, 180, 255, 0.15)',
              background: 'rgba(16, 24, 64, 0.6)',
              backdropFilter: 'blur(20px)',
              WebkitBackdropFilter: 'blur(20px)',
              boxShadow: '0 8px 32px rgba(0, 100, 255, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.05)',
            }}
            bodyStyle={{
              padding: '48px 40px',
              textAlign: 'center',
            }}
            bordered={false}
          >
            <div
              style={{
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                gap: '24px',
              }}
            >
              {/* 发光装饰线 */}
              <div
                style={{
                  width: '60px',
                  height: '3px',
                  background: 'linear-gradient(90deg, transparent, #00d4ff, #a855f7, transparent)',
                  borderRadius: '2px',
                  marginBottom: '4px',
                }}
              />

              <Title
                level={1}
                style={{
                  marginBottom: 0,
                  fontSize: '34px',
                  fontWeight: 700,
                  background: 'linear-gradient(135deg, #00d4ff 0%, #a855f7 50%, #6366f1 100%)',
                  WebkitBackgroundClip: 'text',
                  WebkitTextFillColor: 'transparent',
                  backgroundClip: 'text',
                  letterSpacing: '2px',
                }}
              >
                欢迎使用社区生活服务平台
              </Title>

              {currentUser?.name && (
                <Title
                  level={3}
                  style={{
                    marginTop: 0,
                    marginBottom: 0,
                    fontWeight: 400,
                    color: 'rgba(200, 220, 255, 0.85)',
                    letterSpacing: '1px',
                  }}
                >
                  {`您好，${currentUser.name}`}
                </Title>
              )}

              <Paragraph
                style={{
                  fontSize: '15px',
                  color: 'rgba(180, 200, 240, 0.7)',
                  marginBottom: '12px',
                  lineHeight: '1.8',
                  maxWidth: '560px',
                }}
              >
                这是一个专业的社区生活服务管理平台，帮助您高效管理订单、用户和业务数据。
                <br />
                让我们开始使用系统的强大功能，为社区服务提供更好的体验。
              </Paragraph>

              {/* 状态卡片 */}
              <div
                style={{
                  display: 'flex',
                  gap: '12px',
                  marginTop: '12px',
                  flexWrap: 'wrap',
                  justifyContent: 'center',
                }}
              >
                {[
                  { label: '订单管理', color: '#00d4ff' },
                  { label: '用户管理', color: '#a855f7' },
                  { label: '小区管理', color: '#6366f1' },
                  { label: '资金管理', color: '#06b6d4' },
                ].map((item) => (
                  <div
                    key={item.label}
                    style={{
                      padding: '10px 20px',
                      borderRadius: '10px',
                      border: `1px solid ${item.color}30`,
                      background: `${item.color}10`,
                      color: item.color,
                      fontSize: '13px',
                      fontWeight: 500,
                      cursor: 'pointer',
                      transition: 'all 0.3s ease',
                    }}
                    onMouseEnter={(e) => {
                      const el = e.currentTarget;
                      el.style.background = `${item.color}25`;
                      el.style.borderColor = `${item.color}60`;
                      el.style.boxShadow = `0 0 20px ${item.color}30`;
                      el.style.transform = 'translateY(-2px)';
                    }}
                    onMouseLeave={(e) => {
                      const el = e.currentTarget;
                      el.style.background = `${item.color}10`;
                      el.style.borderColor = `${item.color}30`;
                      el.style.boxShadow = 'none';
                      el.style.transform = 'translateY(0)';
                    }}
                  >
                    {item.label}
                  </div>
                ))}
              </div>
            </div>
          </Card>
        </div>
      </div>
    </PageContainer>
  );
};

export default Welcome;
