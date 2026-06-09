import { PageContainer, ProCard } from '@ant-design/pro-components';
import { Button, Form, Input, InputNumber, message, Space } from 'antd';
import React, { useState, useEffect } from 'react';
import {
  ClockCircleOutlined,
  ProjectOutlined,
  CopyrightOutlined,
  HeartOutlined,
  PictureOutlined,
  HomeOutlined,
  CloudOutlined,
  MailOutlined,
  WechatOutlined,
  KeyOutlined,
} from '@ant-design/icons';
import { request } from 'umi';

// 配置类型定义
interface ConfigData {
  basic: Record<string, string>;
  api: Record<string, string>;
  email: Record<string, string>;
  wx: Record<string, string>;
}

const ConfigPage: React.FC = () => {
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [configData, setConfigData] = useState<ConfigData>({
    basic: {},
    api: {},
    email: {},
    wx: {},
  });

  // 加载配置数据
  useEffect(() => {
    loadConfig();
  }, []);

  const loadConfig = async () => {
    try {
      const res = await request('/dev/system/config/all', { method: 'GET' });
      if (res.code === 200) {
        const data = res.data || {};
        setConfigData({
          basic: data.basic || {},
          api: data.api || {},
          email: data.email || {},
          wx: data.wx || {},
        });
        // 设置表单初始值
        const allValues: Record<string, any> = {};
        Object.entries(data).forEach(([group, items]) => {
          Object.entries(items as Record<string, string>).forEach(([key, value]) => {
            // 将数值类型的字段转换为数字
            const numKeys = ['fuu.payCancelTtl', 'fuu.autoCompleteTtl', 'fuu.completionImagesLimit',
              'fuu.creditUpperLimit', 'fuu.creditLowerLimit', 'fuu.creditDeduction', 'fuu.maxAddress', 'email.port'];
            allValues[key] = numKeys.includes(key) ? (value ? Number(value) : undefined) : value;
          });
        });
        form.setFieldsValue(allValues);
      }
    } catch (error) {
      message.error('加载配置失败');
    }
  };

  const handleSave = async (values: Record<string, any>) => {
    setLoading(true);
    try {
      // 将所有值转为字符串
      const stringValues: Record<string, string> = {};
      Object.entries(values).forEach(([key, value]) => {
        stringValues[key] = value !== undefined && value !== null ? String(value) : '';
      });

      const response = await request('/dev/system/config/save', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        data: stringValues,
      });
      if (response.code === 200) {
        message.success('保存成功');
      } else {
        message.error(response.msg || '保存失败');
      }
    } catch (error) {
      message.error('保存失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageContainer>
      <ProCard>
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSave}
        >
          {/* 基本设置 */}
          <ProCard
            title={
              <Space>
                <ProjectOutlined />
                <span>基本设置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="项目名称"
              name="fuu.name"
              rules={[{ required: true, message: '请输入项目名称' }]}
            >
              <Input placeholder="请输入项目名称" />
            </Form.Item>

            <Form.Item
              label="版本号"
              name="fuu.version"
              rules={[{ required: true, message: '请输入版本号' }]}
            >
              <Input placeholder="请输入版本号" />
            </Form.Item>

            <Form.Item
              label="版权年份"
              name="fuu.copyrightYear"
              rules={[{ required: true, message: '请输入版权年份' }]}
            >
              <Input placeholder="请输入版权年份" prefix={<CopyrightOutlined />} />
            </Form.Item>
          </ProCard>

          {/* 时间设置 */}
          <ProCard
            title={
              <Space>
                <ClockCircleOutlined />
                <span>时间设置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="支付超时时间"
              name="fuu.payCancelTtl"
              rules={[{ required: true, message: '请输入支付超时时间' }]}
              extra="超时未支付自动取消订单的时间（分钟）"
            >
              <InputNumber
                min={1}
                max={1440}
                style={{ width: 200 }}
                addonAfter="分钟"
              />
            </Form.Item>

            <Form.Item
              label="自动完成时间"
              name="fuu.autoCompleteTtl"
              rules={[{ required: true, message: '请输入自动完成时间' }]}
              extra="超时未完成自动完成订单的时间（小时）"
            >
              <InputNumber
                min={1}
                max={720}
                style={{ width: 200 }}
                addonAfter="小时"
              />
            </Form.Item>

            <Form.Item
              label="完成凭证上限"
              name="fuu.completionImagesLimit"
              rules={[{ required: true, message: '请输入完成凭证上限' }]}
              extra="订单完成凭证图片上传数量上限"
            >
              <InputNumber
                min={1}
                max={10}
                style={{ width: 200 }}
                addonAfter="张"
                prefix={<PictureOutlined />}
              />
            </Form.Item>
          </ProCard>

          {/* 信用分设置 */}
          <ProCard
            title={
              <Space>
                <HeartOutlined />
                <span>信用分设置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="信用分上限"
              name="fuu.creditUpperLimit"
              rules={[{ required: true, message: '请输入信用分上限' }]}
              extra="用户初始信用分值"
            >
              <InputNumber
                min={0}
                style={{ width: 200 }}
                addonAfter="分"
              />
            </Form.Item>

            <Form.Item
              label="信用分下限"
              name="fuu.creditLowerLimit"
              rules={[{ required: true, message: '请输入信用分下限' }]}
              extra="用户最低信用分值"
            >
              <InputNumber
                min={0}
                style={{ width: 200 }}
                addonAfter="分"
              />
            </Form.Item>

            <Form.Item
              label="信用分扣除值"
              name="fuu.creditDeduction"
              rules={[{ required: true, message: '请输入信用分扣除值' }]}
              extra="每次违规扣除的信用分值"
            >
              <InputNumber
                min={0}
                style={{ width: 200 }}
                addonAfter="分"
              />
            </Form.Item>
          </ProCard>

          {/* 用户限制 */}
          <ProCard
            title={
              <Space>
                <HomeOutlined />
                <span>用户限制</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="地址数量上限"
              name="fuu.maxAddress"
              rules={[{ required: true, message: '请输入用户地址数量上限' }]}
              extra="用户可以保存的最大地址数量"
            >
              <InputNumber
                min={1}
                max={20}
                style={{ width: 200 }}
                addonAfter="个"
              />
            </Form.Item>
          </ProCard>

          {/* API 配置 */}
          <ProCard
            title={
              <Space>
                <CloudOutlined />
                <span>API 配置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="高德地图 Key"
              name="amap.key"
              extra="用于天气查询等功能，申请地址：https://console.amap.com"
            >
              <Input.Password
                placeholder="请输入高德地图 Web 服务 API Key"
                prefix={<KeyOutlined />}
                visibilityToggle
              />
            </Form.Item>
          </ProCard>

          {/* 邮箱配置 */}
          <ProCard
            title={
              <Space>
                <MailOutlined />
                <span>邮箱配置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="SMTP 服务器"
              name="email.host"
              extra="如：smtp.qq.com、smtp.163.com"
            >
              <Input placeholder="请输入邮箱 SMTP 服务器地址" />
            </Form.Item>

            <Form.Item
              label="SMTP 端口"
              name="email.port"
            >
              <InputNumber
                min={1}
                max={65535}
                style={{ width: 200 }}
                placeholder="587"
              />
            </Form.Item>

            <Form.Item
              label="邮箱账号"
              name="email.user"
            >
              <Input placeholder="请输入邮箱账号" />
            </Form.Item>

            <Form.Item
              label="邮箱密码/授权码"
              name="email.pass"
              extra="QQ邮箱等通常需要填写授权码而非登录密码"
            >
              <Input.Password placeholder="请输入邮箱密码或授权码" />
            </Form.Item>
          </ProCard>

          {/* 微信小程序配置 */}
          <ProCard
            title={
              <Space>
                <WechatOutlined />
                <span>微信小程序配置</span>
              </Space>
            }
            headerBordered
            bordered
            style={{ marginBottom: 16 }}
          >
            <Form.Item
              label="AppID"
              name="wx.miniapp.appid"
              extra="微信小程序 AppID，登录微信开放平台获取"
            >
              <Input placeholder="请输入微信小程序 AppID" />
            </Form.Item>

            <Form.Item
              label="AppSecret"
              name="wx.miniapp.secret"
            >
              <Input.Password placeholder="请输入微信小程序 AppSecret" />
            </Form.Item>
          </ProCard>

          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              保存配置
            </Button>
          </Form.Item>
        </Form>
      </ProCard>
    </PageContainer>
  );
};

export default ConfigPage;
